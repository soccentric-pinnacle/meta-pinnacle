# meta-pinnacle

## Overview

meta-pinnacle is the Yocto layer for Pinnacle images. It holds recipes for the HAL, the validation client, the web configuration daemon and the i.MX board support, and builds them with kas inside Docker on a Linux host.

## How it fits

![How meta-pinnacle fits in](docs/diagrams/system.drawio.svg)

Pinnacle-OS pulls this layer into its kas build. The layer's recipes fetch and build Pinnacle-HAL, Pinnacle-Client and Pinnacle-Configuration.

## Getting started

See [Getting started](docs/getting-started.md).

## License

Dual licensed: AGPL-3.0-only (see [LICENSE](LICENSE)), or a production license for closed-source products (contact info@soccentric.com). Third-party code keeps its own license.
