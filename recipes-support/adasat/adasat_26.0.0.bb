# AI-Generated: written with Devin (Claude Opus 5.5)

SUMMARY = "SAT solver in Ada"
DESCRIPTION = "AdaSAT, the SAT solver which Langkit's support library uses."
HOMEPAGE = "https://github.com/AdaCore/adasat"
LICENSE = "Apache-2.0"
LIC_FILES_CHKSUM = "file://LICENSE;md5=26c9b1f6e8371a7b311e0b88bbc339cb"

SRC_URI = "git://github.com/AdaCore/adasat.git;protocol=https;branch=26.0;tag=v${PV}"
SRCREV = "01e9a19b61ba785878862b8bce5ae8145018ef01"

UPSTREAM_CHECK_GITTAGREGEX = "v(?P<pver>\d+(\.\d+)+)"

inherit gprbuild

ADASAT_OPTS = "-XLIBRARY_TYPE=static -XBUILD_MODE=prod"
ADASAT_PROJECTS = "adasat.gpr"

do_configure[noexec] = "1"

do_compile () {
	for project in ${ADASAT_PROJECTS}; do
		${GPRBUILD} ${ADASAT_OPTS} $project -cargs:Ada -fno-lto -largs -fno-lto
	done
}

do_install () {
	for project in ${ADASAT_PROJECTS}; do
		${GPRINSTALL} -r ${ADASAT_OPTS} $project
	done
}

FILES:${PN}-dev += "${datadir}/gpr ${libdir}/*"
ALLOW_EMPTY:${PN} = "1"

BBCLASSEXTEND = "native"
