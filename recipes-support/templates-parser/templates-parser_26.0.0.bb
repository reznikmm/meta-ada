# AI-Generated: written with Claude Code (Claude Opus 5.5)

SUMMARY = "Templates engine of the Ada Web Server"
DESCRIPTION = "Ada library which parses files and replaces tags in them with given values."
HOMEPAGE = "https://github.com/AdaCore/templates-parser"
LICENSE = "GPL-3.0-or-later WITH GCC-exception-3.1"
LIC_FILES_CHKSUM = "file://COPYING3;md5=d32239bcb673463ab874e80d47fae504 \
                    file://COPYING.RUNTIME;md5=32c8011884adc66905d5314547136874"

SRC_URI = "git://github.com/AdaCore/templates-parser.git;protocol=https;branch=26.0;tag=v${PV} \
           file://0001-tp_shared.gpr-build-each-library-type-in-its-own-dir.patch \
           "
SRCREV = "cc94ff9833cfe776d462b490aac9727b623742c8"

UPSTREAM_CHECK_GITTAGREGEX = "v(?P<pver>\d+(\.\d+)+)"

inherit gprbuild

PACKAGECONFIG ??= ""
PACKAGECONFIG[xmlada] = ",,xmlada"

TP_XMLADA = "${@bb.utils.contains('PACKAGECONFIG', 'xmlada', 'Installed', 'Disabled', d)}"
TP_OPTS = "\
    -XVERSION=${PV} -XPRJ_BUILD=Release -XPRJ_TARGET=Linux -XTP_TASKING=Standard_Tasking \
    -XTP_XMLADA=${TP_XMLADA} -XPROCESSORS=${@oe.utils.parallel_make_argument(d, '%d')} \
"

do_configure () {
	if [ "${TP_XMLADA}" = "Installed" ]; then
		cp config/tp_xmlada_installed.gpr tp_xmlada.gpr
	else
		cp config/tp_xmlada_dummy.gpr tp_xmlada.gpr
	fi
}

do_compile () {
	for type in relocatable static; do
		${GPRBUILD} ${TP_OPTS} -XLIBRARY_TYPE=$type -XXMLADA_BUILD=$type templates_parser.gpr
	done
}

do_install () {
	${GPRINSTALL} ${TP_OPTS} -XLIBRARY_TYPE=relocatable -XXMLADA_BUILD=relocatable --build-var=LIBRARY_TYPE \
		--build-name=relocatable --ali-subdir=${baselib}/templates_parser templates_parser.gpr
	${GPRINSTALL} ${TP_OPTS} -XLIBRARY_TYPE=static -XXMLADA_BUILD=static --build-var=LIBRARY_TYPE \
		--build-name=static --lib-subdir=${baselib}/templates_parser/static \
		--ali-subdir=${baselib}/templates_parser/static templates_parser.gpr
	ln -sf libtemplates_parser-${PV}.so ${D}${libdir}/libtemplates_parser.so
}

FILES_SOLIBSDEV = "${libdir}/libtemplates_parser.so"
FILES:${PN} += "${libdir}/libtemplates_parser-${PV}.so"
FILES:${PN}-dev += "${datadir}/gpr ${libdir}/templates_parser"
FILES:${PN}-staticdev += "${libdir}/templates_parser/static/*.a"
