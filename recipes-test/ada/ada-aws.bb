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

DEPENDS = "aws qemu-native"

inherit gprbuild qemu

do_compile() {
	${GPRBUILD} -XLIBRARY_TYPE=relocatable ada_aws.gpr
}

do_install() {
	${GPRINSTALL} --mode=usage -XLIBRARY_TYPE=relocatable ada_aws.gpr
}

python enable_loopback () {
    try:
        bb.utils.enable_loopback_networking()
    except PermissionError:
        bb.debug(1, "The network isn't isolated")
}

do_run_tests () {
	run="env ${@qemu_wrapper_cmdline(d, '${STAGING_DIR_HOST}', ['${STAGING_DIR_HOST}${libdir}', '${STAGING_DIR_HOST}${base_libdir}'])}"

	$run ${B}/aws-pong &
	server=$!

	status=0
	$run ${B}/aws-ping || status=$?
	kill $server || true
	if [ $status -ne 0 ]; then
		bbfatal "aws-ping failed"
	fi
}
do_run_tests[doc] = "Run the client and the server using qemu-user"
do_run_tests[prefuncs] += "enable_loopback"
do_run_tests[nostamp] = "1"

addtask do_run_tests after do_compile
