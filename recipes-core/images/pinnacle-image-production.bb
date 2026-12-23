SUMMARY = "Pinnacle OS production image"
DESCRIPTION = "Pinnacle platform base with HAL, WebConfig and Instrumentation (where the board supports it). No validation client."
LICENSE = "AGPL-3.0-only"

PINNACLE_VALIDATION_PACKAGES = ""

require recipes-core/images/pinnacle-image.bb

IMAGE_INSTALL:append = " \
    pinnacle-hal \
    webconfigd webconfig-static webconfig-schemas webconfig-manifest \
"
