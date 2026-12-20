# Airlog – Yocto

Yocto layers and build configuration for the **Airlog**, a Qt 6 kiosk app
running on a Raspberry Pi 4B with the Raspberry Pi Touch Display 2 (5-inch).
The app ([dashboard](https://github.com/wakelanaka-airlog/dashboard)) shows home
climate telemetry received over MQTT and a REST API.

Built with the Yocto Project **wrynose** release and `bitbake-setup`.

## Overview

| Item | Value |
|---|---|
| Yocto release | wrynose |
| Machine | `airlog-pi` (based on `raspberrypi4-64`) |
| Distro | `airlog-os` (based on OE-core nodistro, systemd) |
| Image | `airlog-image` |
| Graphics | Qt 6 with the `eglfs` platform, no display server |

## Repository layout

```
yocto/
├── airlog.conf.json                 bitbake-setup configuration template
├── meta-airlog/                     product layer
│   ├── conf/distro/airlog-os.conf   distro policy
│   ├── recipes-airlog/              the airlog app, service and config
│   └── recipes-core/images/         airlog-image
└── meta-airlog-bsp/                 hardware support
    ├── conf/machine/airlog-pi.conf  machine: Pi 4B + Touch Display 2
    ├── recipes-bsp/                 udev rules, boot configuration
    └── ...
```

`meta-airlog` contains everything that would stay the same on another board.
`meta-airlog-bsp` contains everything specific to this hardware.

### External layers

| Layer | Purpose |
|---|---|
| bitbake, openembedded-core | build system and core recipes |
| meta-openembedded (meta-oe, meta-python, meta-networking) | additional libraries, e.g. mosquitto |
| meta-raspberrypi | Raspberry Pi BSP |
| meta-qt6 (branch 6.12) | Qt 6 |

## Setup

### 1. Install bitbake-setup

```bash
python3 -m venv ~/.venvs/bitbake-setup
~/.venvs/bitbake-setup/bin/pip install bitbake-setup
ln -s ~/.venvs/bitbake-setup/bin/bitbake-setup ~/.local/bin/bitbake-setup
```

Don't activate the venv for building: BitBake and devtool need the system Python.

### 2. Configure the top directory (once)

All setups share one top directory with a common `site.conf`, download
directory and sstate cache:

```bash
bitbake-setup settings set --global default top-dir-prefix /path/to/top/dir
bitbake-setup settings set --global default top-dir-name bitbake-builds
bitbake-setup settings set --global default dl-dir /path/to/downloads
```

### 3. Create the setup

```bash
git clone git@github.com:wakelanaka-airlog/yocto.git

bitbake-setup init /path/to/wakelanaka-airlog/yocto/airlog.conf.json
```

This creates `/top-dir-prefix/bitbake-builds/airlog`, with the external layers
in `layers/` and `meta-airlog` / `meta-airlog-bsp` used directly from this
repository.

### 4. Set the app configuration

The airlog recipe generates `/etc/airlog/airlog.env` from variables that are
not stored in git. Set them in the top directory's `site.conf`
(`/top-dir-prefix/bitbake-builds/airlog`):

```bitbake
AIRLOG_MQTT_BROKER_URL = "mqtt://broker.example:1883"
AIRLOG_MQTT_USERNAME = "..."
AIRLOG_MQTT_PASSWORD = "..."
AIRLOG_RESTAPI_URL = "http://api.example:8000"
AIRLOG_RESTAPI_API_KEY ?= "..."
```

Without them, the `airlog` recipe is skipped and the image can't be built.

## Build

```bash
source /top-dir-prefix/bitbake-builds/airlog/build/init-build-env
bitbake airlog-image
```

The first build takes several hours. Later builds reuse the sstate cache and
take minutes.

The output is in `tmp/deploy/images/airlog-pi/`:

| File | Content |
|---|---|
| `airlog-image-airlog-pi.rootfs.wic.bz2` | complete SD card image |
| `airlog-image-airlog-pi.rootfs.wic.bmap` | block map for `bmaptool` |
| `airlog-image-airlog-pi.rootfs.manifest` | list of installed packages |

## Flash

```bash
DEPLOY=$(bitbake-getvar --value DEPLOY_DIR_IMAGE)
lsblk                                   # find the SD card, e.g. /dev/sdb
sudo umount /dev/sdX?*
sudo bmaptool copy \
    --bmap $DEPLOY/airlog-image-airlog-pi.rootfs.wic.bmap \
    $DEPLOY/airlog-image-airlog-pi.rootfs.wic.bz2 \
    /dev/sdX
```

Use the whole disk (`/dev/sdb`), not a partition. Check it twice: `bmaptool`
overwrites the target without asking.

The device boots straight into the app and is reachable as `airlog`. The
hostname is set in `meta-airlog/recipes-core/base-files/base-files_%.bbappend`.
`airlog-os` removes `zeroconf`, so there is no mDNS: `airlog-pi.local` and
`airlog.local` don't resolve. `airlog` resolves only if your router's DNS
knows the name; otherwise use the Pi's IP address.

## Development

### Working on the app

Build the app from a local checkout instead of the pinned commit:

```bash
devtool modify -n airlog ~/path/to/wakelanaka-airlog/dashboard
devtool build airlog
devtool deploy-target airlog root@airlog
ssh root@airlog systemctl restart airlog
```

- `devtool build` builds the working tree as-is, uncommitted changes
  included.
- `deploy-target` only copies files. The running app keeps the old binary
  until `systemctl restart airlog`. The original image files are kept in
  `/.devtool/airlog.preserve`; `devtool undeploy-target airlog root@airlog`
  puts them back.
- If the project folder moves, check `devtool status`: the workspace still
  points to the old path. Run `devtool reset airlog`, then `devtool modify`
  again with the new path.

#### Which build is running on the Pi?

File dates on the device are no help: for reproducible builds, Yocto
stamps packaged files 2011-04-05. Instead:

```bash
# on the Pi
ls /.devtool/            # exists only after a devtool deploy-target
md5sum /usr/bin/airlog

# on the build host, in the build environment
md5sum $(bitbake-getvar -r airlog --value D)/usr/bin/airlog
```

Same checksum: the Pi runs your latest `devtool build`. No `/.devtool/`: it
runs the binary from the SD card image, built from the recipe's `SRCREV`.

When done, push the dashboard changes and update the recipe's `SRCREV`:

```bash
devtool update-recipe -m srcrev airlog
devtool reset airlog
```
