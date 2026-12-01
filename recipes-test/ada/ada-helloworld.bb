# AI-Generated: written with Claude Code (Claude Opus 5.5)

SUMMARY = "Ada Hello World"
LICENSE = "MIT"
LIC_FILES_CHKSUM = "file://${COREBASE}/meta/COPYING.MIT;md5=3da9cfbcb788c80a0384361b4de20420"

SRC_URI = "file://hello.adb \
           file://hello.gpr"

S = "${UNPACKDIR}"

inherit gprbuild

do_compile() {
	${GPRBUILD} hello.gpr
}

do_install() {
	${GPRINSTALL} --mode=usage hello.gpr
}
