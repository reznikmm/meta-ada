# AI-Generated: written with Devin (Claude Opus 5.5)

SUMMARY = "GNAT Components Collection, bindings to GMP and iconv"
DESCRIPTION = "Ada bindings of the GNU Multiple Precision library and of iconv, which GPR2 and Libadalang use."
HOMEPAGE = "https://github.com/AdaCore/gnatcoll-bindings"
LICENSE = "GPL-3.0-or-later WITH GCC-exception-3.1"
LIC_FILES_CHKSUM = "file://COPYING3;md5=d32239bcb673463ab874e80d47fae504 \
                    file://COPYING.RUNTIME;md5=7468d2c379a2467ed99978196b45e152"

SRC_URI = "git://github.com/AdaCore/gnatcoll-bindings.git;protocol=https;branch=26.0;tag=v${PV}"
SRCREV = "4d3761dd658759b06aea4fdf028ba5a4bdf89785"

UPSTREAM_CHECK_GITTAGREGEX = "v(?P<pver>\d+(\.\d+)+)"

inherit gprbuild

DEPENDS += "gmp gnatcoll-core"

GNATCOLL_BINDINGS = "gmp iconv"
GNATCOLL_OPTS = "-XGNATCOLL_VERSION=${PV} -XGNATCOLL_BUILD_MODE=PROD -XGNATCOLL_ICONV_OPT=-lc"
GNATCOLL_TYPES = "static relocatable"
GNATCOLL_TYPES:class-native = "static"

do_configure[noexec] = "1"

do_compile () {
	for type in ${GNATCOLL_TYPES}; do
		for binding in ${GNATCOLL_BINDINGS}; do
			${GPRBUILD} -XLIBRARY_TYPE=$type ${GNATCOLL_OPTS} $binding/gnatcoll_$binding.gpr
		done
	done
}

do_install () {
	for type in ${GNATCOLL_TYPES}; do
		for binding in ${GNATCOLL_BINDINGS}; do
			${GPRINSTALL} -XLIBRARY_TYPE=$type ${GNATCOLL_OPTS} \
				--lib-subdir=${baselib}/gnatcoll_$binding/$type \
				--install-name=gnatcoll_$binding --build-var=LIBRARY_TYPE \
				--build-name=$type $binding/gnatcoll_$binding.gpr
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
