# AI-Generated: written with Claude Code (Claude Opus 5.5)

SUMMARY = "Test client and server for the Ada Web Server"
LICENSE = "MIT"
LIC_FILES_CHKSUM = "file://${COREBASE}/meta/COPYING.MIT;md5=3da9cfbcb788c80a0384361b4de20420"

SRC_URI = "file://ada_aws.gpr \
           file://aws_ping.adb \
           file://aws_pong.adb \
           file://pong_callback.adb \
           file://pong_callback.ads"

S = "${UNPACKDIR}"

DEPENDS = "aws"

inherit gprbuild

do_compile() {
	${GPRBUILD} -XLIBRARY_TYPE=relocatable ada_aws.gpr
}

do_install() {
	${GPRINSTALL} --mode=usage -XLIBRARY_TYPE=relocatable ada_aws.gpr
}
