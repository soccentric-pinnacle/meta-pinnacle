SUMMARY = "Pinnacle Hardware Abstraction Layer"
DESCRIPTION = "HAL library for the Pinnacle platform (Zynq UltraScale+ MPSoC), \
providing hardware abstraction interfaces."
HOMEPAGE = "https://github.com/soccentric-pinnacle/Pinnacle-HAL"
LICENSE = "CLOSED"
# Upstream is a private repo; no LICENSE file is shipped. BitBake requires
# a LIC_FILES_CHKSUM entry. We point at a stable local file.
LIC_FILES_CHKSUM = "file://security.md;md5=d061edcad6211f99dc405bc49252282d"

SRC_URI = " \
    git://github.com/soccentric-pinnacle/Pinnacle-HAL.git;protocol=https;user=git;branch=master \
    file://security.md \
"
SRCREV = "${AUTOREV}"

PV = "1.0+git${SRCPV}"
S = "${UNPACKDIR}/git"

inherit cmake

DEPENDS = "protobuf protobuf-native grpc grpc-native abseil-cpp pkgconfig-native"

OECMAKE_SOURCEPATH = "${S}"
# Force gRPC to be found via pkg-config rather than its CMake config: the gRPC
# config re-includes protobuf's config, which conflicts with the protobuf
# already found (protobuf 5.x libupb target mismatch) and breaks configure.
OECMAKE_EXTRA_OECMAKE = "-DGRPC_CPP_PLUGIN=${STAGING_BINDIR_NATIVE}/grpc_cpp_plugin"

do_configure:prepend() {
    # Skip the gRPC CMake config (which re-includes protobuf and breaks) and
    # always use the pkg-config fallback.
    sed -i -e 's/find_package(gRPC CONFIG QUIET)/set(gRPC_FOUND FALSE)/' \
           -e 's/if(gRPC_FOUND)/if(FALSE)/' ${S}/protos/CMakeLists.txt
}

CXXFLAGS:append = " -Wno-error=unused-result"
LDFLAGS:append = " -Wl,--copy-dt-needed-entries"

do_install() {
    install -d ${D}${libdir}
    find ${B}/lib -maxdepth 1 -name "*.so*" -exec install -m 0755 {} ${D}${libdir}/ \;
    find ${B}/lib -maxdepth 1 -name "*.a" -exec install -m 0644 {} ${D}${libdir}/ \;

    install -d ${D}${bindir}
    find ${B}/bin -maxdepth 1 -type f -exec install -m 0755 {} ${D}${bindir}/ \;

    install -d ${D}${includedir}/${PN}
    find ${S}/src -name "*.h" -o -name "*.hpp" | while read f; do
        install -m 0644 "$f" ${D}${includedir}/${PN}/
    done

    install -d ${D}${docdir}/${PN}
    install -m 0644 ${UNPACKDIR}/security.md ${D}${docdir}/${PN}/security.md
}

FILES:${PN}      += "${libdir}/*.so"
FILES:${PN}-dev  = "${includedir} ${libdir}/cmake ${libdir}/pkgconfig ${datadir}/cmake ${datadir}/${BPN}"
INSANE_SKIP:${PN} += "dev-so"

PRIVATE_LIBS = "libpinnacle-hal*.so"
