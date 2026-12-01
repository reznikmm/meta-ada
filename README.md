# meta-ada

OpenEmbedded layer which adds Ada support to the cross toolchain, the gprbuild
recipe to build Ada software, and Ada libraries such as xmlada, gnatcoll-core
and the Ada Web Server (aws).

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
