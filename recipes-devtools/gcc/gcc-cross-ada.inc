# AI-Generated: written with Claude Code (Claude Opus 5.5)

# The Ada front end is written in Ada and needs a matching native GNAT. The
# runtime and the tools are built separately: the former by libada, the latter
# below as they only get built by default along with the runtime.
LANGUAGES:append = ",ada"
DEPENDS:append = " gnat-native"
EXTRANATIVEPATH:append = " gnat-native"
EXTRA_OECONF:append = " --disable-libada"

do_compile:append () {
	# The static libstdc++ isn't always available on the build host
	sed -i -e '/^GCC_LINK_FLAGS/s/-static-libstdc++//' ${B}/gcc/ada/gcc-interface/Makefile
	oe_runmake -C ${B}/gcc cross-gnattools
}
