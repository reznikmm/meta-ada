# AI-Generated: written with Claude Code (Claude Opus 5.5)

SUMMARY = "GNAT Components Collection, core packages"
DESCRIPTION = "General purpose Ada packages, including JSON, hashing, process and file system support."
HOMEPAGE = "https://github.com/AdaCore/gnatcoll-core"
LICENSE = "GPL-3.0-or-later WITH GCC-exception-3.1 AND BSD-2-Clause AND (Apache-2.0 OR CC0-1.0)"
LIC_FILES_CHKSUM = "file://COPYING3;md5=d32239bcb673463ab874e80d47fae504 \
                    file://COPYING.RUNTIME;md5=7468d2c379a2467ed99978196b45e152 \
                    file://core/src/hash/xxhash/xxhash.h;beginline=1;endline=34;md5=a399f53bfdb5cff030641fb2f625909e"

SRC_URI = "git://github.com/AdaCore/gnatcoll-core.git;protocol=https;branch=26.0;tag=v${PV}"
SRCREV = "8e270f83719d4284782a965edd80246be15b949b"

UPSTREAM_CHECK_GITTAGREGEX = "v(?P<pver>\d+(\.\d+)+)"

inherit gprbuild

GNATCOLL_OPTS = "-XGNATCOLL_VERSION=${PV} -XGNATCOLL_OS=unix -XGNATCOLL_BUILD_MODE=PROD"
GNATCOLL_TYPES = "static relocatable"
GNATCOLL_TYPES:class-native = "static"

GNATCOLL_COMPONENTS = "minimal core"
GNATCOLL_COMPONENTS:class-native = "minimal core projects"
DEPENDS:append:class-native = " libgpr"

GPR_PROJECT_PATH:prepend = "${S}/minimal:${S}/core:"

do_configure[noexec] = "1"

do_compile () {
	for type in ${GNATCOLL_TYPES}; do
		for lib in ${GNATCOLL_COMPONENTS}; do
			[ $lib = minimal ] || ${GPRBUILD} -XLIBRARY_TYPE=$type ${GNATCOLL_OPTS} $lib/gnatcoll_$lib.gpr
		done
	done
}

do_install () {
	for type in ${GNATCOLL_TYPES}; do
		for lib in ${GNATCOLL_COMPONENTS}; do
			${GPRINSTALL} -XLIBRARY_TYPE=$type ${GNATCOLL_OPTS} \
				--lib-subdir=${baselib}/gnatcoll_$lib/$type \
				--install-name=gnatcoll_$lib --build-var=LIBRARY_TYPE --build-var=GNATCOLL_BUILD \
				--build-name=$type $lib/gnatcoll_$lib.gpr
		done
	done

	for lib in $(find ${D}${libdir}/gnatcoll_* -name '*.so.${PV}'); do
		name=$(basename $lib)
		mv -f $lib ${D}${libdir}/$name
		ln -sr ${D}${libdir}/$name $lib
		ln -sf $name ${D}${libdir}/${name%.${PV}}
	done

	rm -rf ${D}${datadir}/examples
}

FILES:${PN}-dev += "${datadir}/gpr ${libdir}/gnatcoll_*"
FILES:${PN}-staticdev += "${libdir}/gnatcoll_*/static/*/*.a ${libdir}/gnatcoll_*/static/*.a"

BBCLASSEXTEND = "native"
