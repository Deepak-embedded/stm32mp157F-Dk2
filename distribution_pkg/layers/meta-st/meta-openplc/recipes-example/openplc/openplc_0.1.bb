SUMMARY = "OpenPLC Runtime"
LICENSE = "MIT"

LIC_FILES_CHKSUM = "file://LICENSE;md5=1ebbd3e34237af26da5dc08a4e440464"

SRC_URI = "git://github.com/thiagoralves/OpenPLC_v3.git;branch=master;protocol=http"
SRC_URI += "file://fix-dnp3-includes.patch"
SRCREV = "b5d41356dab4aeadca0dd7ca64ba542f870b595d"

S = "${WORKDIR}/git"

inherit python3native
do_configure() {
    :
}
DEPENDS += " \
    python3 \
    autoconf-native \
    automake-native \
    libtool-native \
    pkgconfig-native \
    flex-native \
    bison-native \
    cmake-native \
    openssl \
"

RDEPENDS:${PN} += " \
    python3 \
    libmodbus\
    python3-flask \
    python3-pymodbus \
    python3-pyserial \
    python3-flask-login \
    python3-flask-sqlalchemy \
    python3-flask-jwt-extended \
    python3-dotenv \
    bash\
    perl\
"
do_compile() {
    cd ${S}/utils/matiec_src
    autoreconf -i
    ./configure \
    --host=${HOST_SYS} \
    --build=${BUILD_SYS} \
    --prefix=/usr
    oe_runmake


    cd ${S}/utils/dnp3_src
    mkdir -p build
    cd build
    cmake .. \
        -DCMAKE_EXE_LINKER_FLAGS="-Wl,--hash-style=gnu" \
        -DCMAKE_INSTALL_PREFIX=/usr \
        -DCMAKE_SKIP_RPATH=ON \
        -DCMAKE_BUILD_TYPE=Release
    oe_runmake

    cd ${S}/utils/glue_generator_src
    ${CXX} ${CXXFLAGS} glue_generator.cpp -o glue_generator ${LDFLAGS}


    # =========================
    # LIBMODBUS
    # =========================
    cd ${S}/utils/libmodbus_src
    ./autogen.sh || true
 
    ./configure \
        --host=${HOST_SYS} \
        --build=${BUILD_SYS} \
        --prefix=/usr

    oe_runmake
}
do_install() {
    # Create directory
    install -d ${D}/opt/openplc

    # Copy all source
    cp -r ${S}/* ${D}/opt/openplc/
    # Install iec2c binary
    install -m 0755 ${S}/utils/matiec_src/iec2c ${D}/opt/openplc/webserver/
    install -m 0755 ${S}/utils/glue_generator_src/glue_generator \
    ${D}/opt/openplc/webserver/core/

    # Install DNP3 libs
    # install -d ${D}/usr/lib
    # install -m 0755 ${S}/utils/dnp3_src/build/lib*.so ${D}/usr/lib/

    # Install headers
    # install -d ${D}/usr/include
    # cp -r ${S}/utils/dnp3_src/cpp/libs/include/* ${D}/usr/include/



    install -d ${D}/opt/openplc/utils/libmodbus_src/src/.libs

    install -m 0755 \
        ${S}/utils/libmodbus_src/src/.libs/libmodbus.so.5.1.0 \
        ${D}/opt/openplc/utils/libmodbus_src/src/.libs/
        
    #Remove build sources (after extracting binary)
    rm -rf ${D}/opt/openplc/utils/matiec_src
    rm -rf ${D}/opt/openplc/.git
    rm -rf ${D}/opt/openplc/docs
    rm -rf ${D}/opt/openplc/utils/dnp3_src/build/CMakeFiles
    # Remove autotools/cache/build garbage
    rm -rf ${D}/opt/openplc/utils/libmodbus_src/autom4te.cache
    rm -rf ${D}/opt/openplc/utils/libmodbus_src/m4
    rm -rf ${D}/opt/openplc/utils/libmodbus_src/build-aux

    find ${D}/opt/openplc/utils/libmodbus_src -name "Makefile" -delete
    find ${D}/opt/openplc/utils/libmodbus_src -name "*.la" -delete
    find ${D}/opt/openplc/utils/libmodbus_src -name "*.o" -delete
    find ${D}/opt/openplc/utils/libmodbus_src -name "*.lo" -delete
    find ${D}/opt/openplc/utils/libmodbus_src -name "*.Plo" -delete
    find ${D}/opt/openplc/utils/libmodbus_src -name "config.log" -delete
    find ${D}/opt/openplc/utils/libmodbus_src -name "config.status" -delete
    find ${D}/opt/openplc/utils/libmodbus_src -name "libtool" -delete
    find ${D}/opt/openplc/utils/libmodbus_src -type l -delete

   # Remove build libs from OpenPLC directory
    # rm -rf ${D}/opt/openplc/utils/dnp3_src/build
    #  REMOVE problematic scripts
}

FILES:${PN} += "/opt/openplc"



# FILES:${PN} += "/usr/lib/lib*.so"
# FILES:${PN}-dev += "/usr/include"
# INSANE_SKIP:${PN}-dev += "dev-elf"
