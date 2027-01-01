# meta-pinnacle

Yocto layer for Pinnacle on NXP i.MX 93 (FRDM).

Pinnacle-OS adds this layer to its build to create flashable Linux images and update packages. The layer holds the image recipes, board changes, system services and update scripts. Most users should build through [Pinnacle-OS](https://github.com/soccentric-pinnacle/Pinnacle-OS) and come here to change what goes into an image.

## Features

- Production, validation and 20 market-specific images
- Fixes for NXP BSP recipes: firmware, graphics, multimedia and UEFI
- A headless distribution, `fsl-imx-headless`, without the graphical stack
- U-Boot boot script with a boot counter
- SWUpdate configuration and scripts for A/B system slots
- Boot log capture and disk usage checks

## Status

Known gaps:

- **Updates do not work yet.** `make swu` leaves the kernel and device tree names in `sw-description` unfilled.
- **Rollback is incomplete.** The boot script counts failed boots, but does not switch back to the old slot.
- **A new slot can never be confirmed.** `swupdate-bootcheck.sh` waits for `pinnacle-services.service`, which no recipe installs.
- **No results recorded.** No build, boot or update result for this layer on real hardware is recorded here. Treat images as development builds.
- **Instrumentation is not in the image.** The layer has no recipe for it. Pinnacle-OS takes the recipe from Pinnacle-Instrumentation, which does not list this board as compatible.
- **Builds are not reproducible.** The Pinnacle-HAL, Pinnacle-Client and WebConfig recipes follow the latest commit of their branch, so two builds can use different sources.
- **The extra kernel settings are not used.** `recipes-kernel/linux/files/pinnacle-base.cfg` is present, but no recipe applies it.
- **Raspberry Pi leftovers.** `rpi5-*` recipes, `wic/sdimage-rpi5.wks` and `swupdate/README.md` come from another platform. The Pinnacle images do not use them.

## Requirements

| Item | Value |
|---|---|
| Yocto series | `scarthgap`, `walnascar` (Pinnacle-OS uses `walnascar`) |
| Layers needed | `core`, `freescale-layer`, `openembedded-layer`, `networking-layer`, `swupdate` |
| Yocto machine | `imx93-11x11-lpddr4x-frdm` |
| Layer priority | 10 |

The names are the ones in `conf/layer.conf`. Pinnacle-OS fetches all of these layers for you.

## Quick start

You need a Linux host with Docker, GNU Make, Git and curl. A Yocto build can take 100 GB of disk space or more and some hours.

```bash
git clone https://github.com/soccentric-pinnacle/Pinnacle-OS.git
cd Pinnacle-OS
make setup
make build frdm-imx93
```

Find your card or disk with `lsblk`, then write the image to it. **This erases the device.**

```bash
make flash frdm-imx93 DEVICE=/dev/sdX
```

To work on the layer itself, clone it:

```bash
git clone https://github.com/soccentric-pinnacle/meta-pinnacle.git
```

Pinnacle-OS checks the layer out to `meta/meta-pinnacle`, as set in its `kas/repos/meta-pinnacle.yaml`. That file follows `master`.

## Images

| Image | Use |
|---|---|
| `pinnacle-image` | Base system with Pinnacle-HAL and Pinnacle-Client; the other images build on it |
| `pinnacle-image-production` | For products: Pinnacle-HAL and WebConfig, without Pinnacle-Client |
| `pinnacle-image-ivv` | Production plus Pinnacle-Client, for verification and validation |

There are 20 more images for specific markets, such as `pinnacle-image-robotics` and `pinnacle-image-medical`. They are all in `recipes-core/images/`. They keep the validation client by default, and add compilers and debugging tools, so do not use them as they are for products.

Pinnacle-OS builds the production and validation images by default.

### Logging in

The `pinnacle` account is locked and has no password. Add an SSH key to log in.

### Disk layout

- `wic/sdimage-imx93.wks`: selected by Pinnacle-OS

| Label | Size | Purpose |
|---|---|---|
| `boot` | 512 MiB | Kernel, device tree and boot files |
| `rootfs-a` | 8 GiB | System slot A |
| `rootfs-b` | 8 GiB | System slot B |
| `home` | 512 MiB | User data, kept by updates |

## Updates

1. `pre-install.sh` finds the inactive slot and backs up the kernel and device tree.
2. SWUpdate writes the new system to that slot.
3. `post-install.sh` points `extlinux.conf` at the new slot and sets the U-Boot boot counter.
4. After the reboot, `swupdate-bootcheck` should confirm the slot; see Status.

This is the intended flow. It does not work end to end yet.

`scripts/generate-swu-keys.sh` creates signing keys. Never commit the private key.

## Configuration

WebConfig listens on port 8443 and, without encryption, on port 80. Change this in `recipes-apps/webconfig/files/webconfigd.env`.

Wi-Fi is not configured by default. Add your network in `recipes-connectivity/pinnacle-connectivity/files/wpa_supplicant-wlan0.conf`.

## Commands

These run in this repository:

| Command | Purpose |
|---|---|
| `make help` | List the targets |
| `make image frdm-imx93` | Build `pinnacle-image` in Docker |
| `make sdk frdm-imx93` | Build the SDK installer |
| `make esdk frdm-imx93` | Build the extensible SDK installer |
| `make shell frdm-imx93` | Open a shell in the build container |
| `make flash frdm-imx93 DEVICE=/dev/sdX` | Write the image; erases the device |
| `make clean` | Delete `build/` |
| `make clean-all` | Also delete downloads and the build cache |
| `make ci` | Run `bootstrap.sh`, which runs the stages in `.basecamp.yml` |

`make build`, `make setup`, `make test` and `make lint` only print a message.

The local build is a second way to build, separate from Pinnacle-OS. It makes `pinnacle-image`, not the production or validation image.

## Testing

This layer has no automated tests. Build an image in Pinnacle-OS, then check boot, login, network, update and rollback on your board.

## Repository layout

| Path | Contents |
|---|---|
| `conf/` | Layer configuration |
| `kas/` | Board and source configuration for the local build |
| `docker/` | Build container and SDK image files |
| `feature/` | Notes on the general build template |
| `recipes-apps/` | WebConfig and application recipes |
| `recipes-bsp/` | Board support, HAL and client recipes |
| `recipes-connectivity/` | Network setup |
| `recipes-core/` | Images, package groups and system services |
| `recipes-devtools/` | Build tool recipes |
| `recipes-extended/` | Changes to extended system packages |
| `recipes-fsl/` | Change to the NXP microcontroller demo recipe |
| `recipes-graphics/` | Fixes for graphics recipes |
| `recipes-kernel/` | Kernel settings and patches |
| `recipes-multimedia/` | Camera and multimedia recipes |
| `recipes-support/` | Support libraries and SWUpdate build settings |
| `recipes-swupdate/` | Update configuration and boot checks for the device |
| `scripts/` | Helper scripts |
| `swupdate/` | Update package description and install scripts |
| `wic/` | Disk layouts |
| `docs/` | Overview, getting started, system diagram |

## How it fits

![How meta-pinnacle fits in](docs/diagrams/system.drawio.svg)

Pinnacle-OS pulls this layer into its kas build. The layer's recipes fetch and build Pinnacle-HAL, Pinnacle-Client and Pinnacle-Configuration.

## Documentation

- [Overview](docs/overview.md)
- [Getting started](docs/getting-started.md)
- [Changelog](CHANGELOG.md)

## Contributing

See [CONTRIBUTING.md](CONTRIBUTING.md). Report security problems as described in [SECURITY.md](SECURITY.md).

## License

Dual licensed: AGPL-3.0-only ([LICENSE](LICENSE)) or a [proprietary license](LICENSE-PROPRIETARY.md). Third-party code keeps its own license.
