# AI-Generated: written with Claude Code (Claude Opus 5.5)

SUMMARY = "Test for Ada software which uses a library"
LICENSE = "MIT"
LIC_FILES_CHKSUM = "file://${COREBASE}/meta/COPYING.MIT;md5=3da9cfbcb788c80a0384361b4de20420"

SRC_URI = "file://ada_xml.adb \
           file://ada_xml.gpr"

S = "${UNPACKDIR}"

DEPENDS = "xmlada"

inherit gprbuild

do_compile() {
	for type in static relocatable; do
		${GPRBUILD} -XLIBRARY_TYPE=$type ada_xml.gpr
	done
}

do_install() {
	for type in static relocatable; do
		${GPRINSTALL} --mode=usage -XLIBRARY_TYPE=$type ada_xml.gpr
	done
}
