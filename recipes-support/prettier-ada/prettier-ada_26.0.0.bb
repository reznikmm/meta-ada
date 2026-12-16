# AI-Generated: written with Devin (Claude Opus 5.5)

SUMMARY = "Pretty printer library for Ada"
DESCRIPTION = "A port of the document algebra of Prettier, which Langkit's support library uses."
HOMEPAGE = "https://github.com/AdaCore/prettier-ada"
LICENSE = "Apache-2.0-with-LLVM-exception"
LIC_FILES_CHKSUM = "file://LICENSE.txt;md5=e294e117d1b9e8791ea6d983eb58f578"

SRC_URI = "git://github.com/AdaCore/prettier-ada.git;protocol=https;branch=26.0;tag=v${PV}"
SRCREV = "2299fce43c74e7e1dea4ecdef7bc7bcd6ffc8b94"

UPSTREAM_CHECK_GITTAGREGEX = "v(?P<pver>\d+(\.\d+)+)"

inherit gprbuild

DEPENDS += "gnatcoll-core vss-text"

PRETTIER_ADA_OPTS = "-XLIBRARY_TYPE=static -XPRETTIER_ADA_BUILD_MODE=prod"
PRETTIER_ADA_PROJECTS = "prettier_ada.gpr"

do_configure[noexec] = "1"

do_compile () {
	for project in ${PRETTIER_ADA_PROJECTS}; do
		${GPRBUILD} ${PRETTIER_ADA_OPTS} $project
	done
}

do_install () {
	for project in ${PRETTIER_ADA_PROJECTS}; do
		${GPRINSTALL} -r ${PRETTIER_ADA_OPTS} $project
	done
}

FILES:${PN}-dev += "${datadir}/gpr ${libdir}/*"
ALLOW_EMPTY:${PN} = "1"

BBCLASSEXTEND = "native"
