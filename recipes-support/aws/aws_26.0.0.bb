# AI-Generated: written with Claude Code (Claude Opus 5.5)

SUMMARY = "Ada Web Server"
DESCRIPTION = "HTTP, HTTPS, WebSocket, SOAP and SMTP framework for Ada, with a server and a client."
HOMEPAGE = "https://github.com/AdaCore/aws"
LICENSE = "GPL-3.0-or-later WITH GCC-exception-3.1"
LIC_FILES_CHKSUM = "file://COPYING3;md5=d32239bcb673463ab874e80d47fae504 \
                    file://COPYING.RUNTIME;md5=32c8011884adc66905d5314547136874"

SRC_URI = "git://github.com/AdaCore/aws.git;protocol=https;branch=26.0;tag=v${PV} \
           file://0001-Use-an-external-templates_parser-library.patch \
           file://0002-Use-an-external-zlib_ada-library.patch \
           file://0003-aws.gpr-set-the-version-of-the-shared-library.patch \
           file://aws_config.gpr \
           file://aws_lib_shared.gpr \
           file://aws_xmlada.gpr \
           "
SRCREV = "2e783e32f15f9de271a4ca2de5168bcf37d23fc2"

UPSTREAM_CHECK_GITTAGREGEX = "v(?P<pver>\d+(\.\d+)+)"

CVE_PRODUCT = "ada_web_server"

inherit gprbuild

DEPENDS += "gnat-native gnatcoll-core openssl templates-parser zlib-ada"
EXTRANATIVEPATH += "gnat-native"

PACKAGECONFIG ??= ""
PACKAGECONFIG[xmlada] = ",,xmlada"

GPR_PROJECT_PATH:prepend = "${B}/projects:"

AWS_XMLADA = "${@bb.utils.contains('PACKAGECONFIG', 'xmlada', 'Installed', 'Disabled', d)}"
AWS_OPTS = "\
    -XPRJ_BUILD=Release -XPRJ_TARGET=UNIX -XPRJ_SOCKLIB=gnat -XPRJ_LDAP=Disabled -XPRJ_LAL=Disabled \
    -XPRJ_XMLADA=${AWS_XMLADA} -XSOCKET=openssl -XSSL_DYNAMIC=false -XTARGET=${HOST_SYS} \
    -XAWS_LIBDIR=${STAGING_LIBDIR} -XAWS_VERSION=${PV} \
    -XTGT_DIR=${B}/${HOST_SYS} -XPROCESSORS=${@oe.utils.parallel_make_argument(d, '%d')} \
    -XLIBRARY_TYPE=relocatable -XXMLADA_BUILD=relocatable \
"

do_configure () {
	rm -rf ${S}/include/zlib*

	install -d ${B}/projects
	install -m 0644 ${UNPACKDIR}/aws_*.gpr ${B}/projects/
	if [ "${AWS_XMLADA}" = "Installed" ]; then
		sed -i -e '/^abstract project/i with "xmlada";' ${B}/projects/aws_xmlada.gpr
	fi

	setup=${B}/${HOST_SYS}/setup
	install -d $setup/src $setup/obj

	cd $setup/obj
	gnatmake -aI${S}/config/setup xoscons -o ../xoscons -largs ${BUILD_LDFLAGS}

	cd $setup/src
	cp ${S}/config/setup/os_lib-tmplt.c .
	${CC} -C -E -DTARGET=\"${HOST_SYS}\" -DSOCKET_openssl os_lib-tmplt.c > os_lib-tmplt.i
	${CC} -S os_lib-tmplt.i
	../xoscons os_lib
	rm -f os_lib-tmplt.*
}

do_compile () {
	${GPRBUILD} ${AWS_OPTS} aws.gpr
}

do_install () {
	${GPRINSTALL} ${AWS_OPTS} --no-build-var --ali-subdir=${baselib}/aws aws.gpr
	ln -sf libaws.so.${PV} ${D}${libdir}/libaws.so
	sed -i -e '/package Linker is/,/end Linker;/d' ${D}${datadir}/gpr/aws.gpr

	rm -rf ${D}${datadir}/examples ${D}${datadir}/gps
}

FILES:${PN}-dev += "${datadir}/gpr ${libdir}/aws"
