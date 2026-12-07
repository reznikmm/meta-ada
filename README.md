# meta-ada

OpenEmbedded layer which adds Ada support to the cross toolchain, the gprbuild
recipe to build Ada software, Ada libraries such as xmlada, gnatcoll-core and
the Ada Web Server (aws), and the AUnit unit testing framework.

It needs the wrynose branch of openembedded-core with GCC 15.3, no changes to
openembedded-core are needed.

## How to use

Install GNAT on the build host. It can be older than the GCC of the cross
toolchain, as it is only used to build a native GNAT of the same version:

```shell
dnf install gcc-gnat libgnat-devel   # Fedora
apt install gnat                     # Debian
```

Add the layer:

```shell
bitbake-layers add-layer ../meta-ada
```

Adding the layer does not change any build. Enable Ada in `local.conf` or in
the distro configuration:

```
ADA = ",ada"
```

Then test:

```shell
bitbake ada-helloworld ada-xmlada ada-aws
oe-selftest -r ada
```

Recipes for Ada software use `inherit gprbuild`, see `recipes-test/ada` for
examples.

gnatcoll-core, aws, templates-parser and zlib-ada install a relocatable and a
static library. Projects which use them pick one with `-XLIBRARY_TYPE=static`;
the relocatable one is the default, except for gnatcoll-core.

Recipes of Ada code which their layer maintains can set `GPRBUILD_STRICT = "1"`
to build it with all warnings as errors, validity checks, assertions and the
GNAT style checks with lines of up to 120 characters
(`GPRBUILD_STRICT_ADAFLAGS`).

## Crates of Alire

recipetool can create recipes from the [index of Alire](https://alire.ada.dev):

```shell
recipetool create -o recipes-support/hmac/ alire://hmac        # latest release
recipetool create -o recipes-support/hmac/ alire://hmac=2.0.0
```

The recipes inherit the alire class, alr isn't used. Check the license, and create
the recipes for the dependencies which recipetool warns about. Build actions of
the crate have to be implemented in the recipe. Set `ALIRE_INDEX` to use a local
copy of the index.

## Updating GCC

The layer uses the GCC includes of openembedded-core. When GCC gets upgraded
there, rename `gnat-native_*.bb`, `libada_*.bb` and `gcc-cross_*.bbappend`.

## Known limitations

* No musl support, the Ada runtime of GCC needs glibc functions.
* No Ada in the target and SDK compilers.
* The gprbuild class does not support C++.

## Maintainer

* Maxim Reznik <reznikmm@gmail.com>

Send patches as pull requests to https://github.com/reznikmm/meta-ada. See
[SECURITY.md](SECURITY.md) for security issues.
