# Getting started

## Prerequisites

- `make` and Docker usable without sudo (`make setup` checks this).
- Network access to fetch upstream layers and sources.

## Build

```bash
make build
make sdk
make esdk
make swu
```

## Run

Flash a built image to an SD card or eMMC (this overwrites the device):

```bash
make flash DEVICE=/dev/sdX
```

## Test

Not applicable: the Makefile has no test target.

## Troubleshooting

No known issues recorded.
