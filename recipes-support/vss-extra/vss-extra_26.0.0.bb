# AI-Generated: written with Devin (Claude Opus 5.5)

SUMMARY = "VSS, JSON, XML, regular expressions and OS for Ada"
DESCRIPTION = "The JSON, XML, regular expression and operating system packages of VSS."
HOMEPAGE = "https://github.com/AdaCore/vss-extra"
LICENSE = "Apache-2.0 WITH LLVM-exception"
LIC_FILES_CHKSUM = "file://LICENSE.txt;md5=6a387e224e5e48470963e4003803d9c2"

SRC_URI = "git://github.com/AdaCore/vss-extra.git;protocol=https;branch=26.0;tag=v${PV}"
SRCREV = "a9d466d7d75c555676654b71a0d92e946ea4688d"

UPSTREAM_CHECK_GITTAGREGEX = "v(?P<pver>\d+(\.\d+)+)"

inherit gprbuild

DEPENDS += "vss-text xmlada"

VSS_EXTRA_OPTS = "-XLIBRARY_TYPE=static"
VSS_EXTRA_PROJECTS = "gnat/vss_json.gpr gnat/vss_regexp.gpr gnat/vss_os.gpr gnat/vss_xml.gpr gnat/vss_xml_xmlada.gpr gnat/vss_xml_templates.gpr"

do_configure[noexec] = "1"

do_compile () {
	for project in ${VSS_EXTRA_PROJECTS}; do
		${GPRBUILD} ${VSS_EXTRA_OPTS} $project
	done
}

do_install () {
	for project in ${VSS_EXTRA_PROJECTS}; do
		${GPRINSTALL} -r ${VSS_EXTRA_OPTS} $project
	done
}

FILES:${PN}-dev += "${datadir}/gpr ${libdir}/*"
ALLOW_EMPTY:${PN} = "1"

BBCLASSEXTEND = "native"
