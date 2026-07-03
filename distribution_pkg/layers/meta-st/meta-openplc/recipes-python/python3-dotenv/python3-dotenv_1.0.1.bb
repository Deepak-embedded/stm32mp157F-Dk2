SUMMARY = "Read key-value pairs from .env file"
LICENSE = "BSD-3-Clause"

inherit pypi setuptools3

PYPI_PACKAGE = "python-dotenv"

SRC_URI[sha256sum] = "e324ee90a023d808f1959c46bcbc04446a10ced277783dc6ee09987c37ec10ca"
PN = "python3-dotenv"
LIC_FILES_CHKSUM = "file://LICENSE;md5=e914cdb773ae44a732b392532d88f072"
RDEPENDS:${PN} += "python3"
