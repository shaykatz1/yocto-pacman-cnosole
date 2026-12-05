# Yocto Pacman Console

A Raspberry Pi 4 boots from an SD card directly into a playable console game. Keyboard and HDMI display are required. The same Yocto image recipe also targets ARM64 QEMU, where the host terminal supplies the display and keyboard. The Raspberry Pi SD-card image is **47.73 MB** uncompressed and **8.42 MB** compressed. Both root filesystem manifests contain ten packages.


## Architecture

| | QEMU | Raspberry Pi 4 |
|---|---|---|
| Machine | `qemuarm64`, 64-bit AArch64 | `raspberrypi4`, 32-bit ARM hard-float |
| Kernel and storage | `linux-yocto`, VirtIO block, ext4 rootfs | `linux-raspberrypi`, SD/MMC, ext4 root on the SD card |
| Game console | `ttyAMA0`, `TERM=xterm-256color`, 80 × 40 | `tty1`, `TERM=linux`, display and USB keyboard |

**Boot path.** The kernel provides device nodes through devtmpfs. BusyBox init reads `/etc/inittab` and launches the game directly on the selected console. The entry sets `TERM` and uses `su` to request the `games` account for `/usr/bin/pacman`. The `respawn` action starts a new session when the game exits. There is no login prompt. The Pi adds `loglevel=4` to keep routine kernel messages off the board.

**Build layout.** Both kas configurations include `kas/common.yml`, which selects the `pacman` distribution and the `pacman-image` target. Project changes live in `meta-pacman/`. The layer uses `BBFILES_DYNAMIC` to apply the Raspberry Pi kernel changes only when the Pi board support package (BSP) is present. QEMU needs only Poky and the project layer.

**Game integration.** The recipe fetches pacman4console 1.3 and checks its SHA-256. The source archive includes prebuilt binaries, so the recipe runs `make clean` before cross-compiling. The first patch passes Yocto’s compiler and flags to the build and stages only the game and nine levels. The second patch fixes a bug in the game's timing loop (Occasional freezes observed in testing). The original game depends on `ncurses`, which is declared as a build dependency. Since recommended packages are disabled to reduce the image size, `ncurses-terminfo-base` is explicitly included as a runtime dependency.

### Size and functionality

**Userspace.** The image explicitly installs four packages: `base-files`, `base-passwd`, `busybox` and `pacman4console`. Their runtime dependencies bring the total to ten packages. To reduce the image size, recommended packages and additional locales are excluded. Package test support is disabled, and the system relies on the kernel’s `devtmpfs` to manage device nodes. Poky’s default C library (`glibc`) is retained for compatibility. To maintain a consistent build configuration across both targets, `EXTRA_IMAGE_FEATURES` is explicitly cleared in `kas/common.yml`, removing the `debug-tweaks` setting used during development.

**Kernel.** Both kernels are optimized for size using `CONFIG_CC_OPTIMIZE_FOR_SIZE`. Networking is disabled through `CONFIG_NET`, as the game is offline. Unused storage subsystems are disabled. QEMU relies on `VirtIO` block storage and a serial console, allowing graphics and USB support to be removed. The Raspberry Pi keeps SD card, display and USB keyboard support.

**Boot.** The default Raspberry Pi BSP includes firmware variants, device trees and overlays for multiple hardware configurations. IMAGE_BOOT_FILES is overridden to retain the standard firmware, BCM2711 device trees, the required display overlay and the kernel. Since the firmware reads the FAT boot partition before Linux starts, FAT filesystem support is also disabled in the kernel.

**SD-card layout.** A custom Wic configuration removes the default minimum boot partition size, allowing Wic to calculate it dynamically based on its contents while retaining the default alignment and free-space settings. This reduced the uncompressed SD-card image from 160.98 MB to 47.73 MB (70.35%). The compressed image size remained approximately 8.42 MB because unused space compresses efficiently.

## Build from source

The build host ran Ubuntu 24.04 on x86-64 with kas 5.5, Yocto 5.0.21 (Scarthgap) and BitBake 2.8.1. Install the [Yocto Scarthgap host packages for Ubuntu](https://docs.yoctoproject.org/5.0.21/ref-manual/system-requirements.html#ubuntu-and-debian) and `python3-venv`. Use a regular user account with network access.

```bash
sudo apt update
sudo apt install python3-venv

python3 -m venv ~/kas-venv
source ~/kas-venv/bin/activate
python -m pip install 'kas==5.5'

export KAS_WORK_DIR="$HOME/yocto-work"
mkdir -p "$KAS_WORK_DIR"
cd "$KAS_WORK_DIR"
git clone https://github.com/shaykatz1/yocto-pacman-cnosole.git pacman-project
cd pacman-project
```

Build each machine in its own directory. Both configurations target `pacman-image` and share downloads and sstate (cached build results). Kas generates the configuration.

```bash
export KAS_BUILD_DIR="$KAS_WORK_DIR/build-qemuarm64"
kas build kas/qemu.yml

export KAS_BUILD_DIR="$KAS_WORK_DIR/build-raspberrypi4"
kas build kas/raspberrypi.yml
```

<details>
<summary>Troubleshooting — Ubuntu 24.04 AppArmor restrictions</summary>

BitBake uses user namespaces to isolate build tasks from the network.
Ubuntu 24.04 restricts this functionality through AppArmor, which may
cause the following error:

`ERROR: User namespaces are not usable by BitBake, possibly due to AppArmor.`

If AppArmor is confirmed as the cause, a dedicated profile can be created
to allow BitBake to use user namespaces while preserving the system-wide
restriction.

```bash
sudo tee /etc/apparmor.d/yocto-bitbake > /dev/null <<EOF
abi <abi/4.0>,
include <tunables/global>

profile yocto-bitbake "$KAS_WORK_DIR/poky/bitbake/bin/bitbake" flags=(unconfined) {
    userns,
}
EOF

sudo apparmor_parser -r /etc/apparmor.d/yocto-bitbake
```

Retry the build as a regular user. Only apply this profile to a trusted BitBake installation.

</details>




| Pinned input | Scarthgap commit |
|---|---|
| Poky | `1397cd85032d1582fa4f2512a3f378d71ca39291` |
| meta-raspberrypi (Pi only) | `018d44467c4f09eb63f8ea5e86e85d755250cf89` |

### Run the game

**QEMU.** Use a terminal at least 80 columns wide and 40 rows high. From the project directory, launch the built image on the serial console.

```bash
export KAS_BUILD_DIR="$KAS_WORK_DIR/build-qemuarm64"
kas shell kas/qemu.yml -c 'runqemu qemuarm64 nographic nonetwork'
```

**Raspberry Pi 4.** Decompress the full SD-card image from the Pi deployment directory.

```bash
pi_dir="$KAS_WORK_DIR/build-raspberrypi4/tmp/deploy/images/raspberrypi4"
bzip2 -dc "$pi_dir/pacman-image-raspberrypi4.rootfs.wic.bz2" > pacman.wic
```

Write `pacman.wic` as a raw disk image to the intended SD card. RPI Imager software can be used. Insert it in the Pi, connect a display and USB keyboard, and power on.

**Controls.** Use the arrow keys or WASD to change direction. Press P to pause and any key to resume. Press Q to exit the current game. BusyBox is configured to start a fresh session automatically.

## Runtime packages

Both targets use the same ten packages, down from 25 on QEMU (60% fewer) and 27 on the Pi (~63% fewer). The image selects **four** directly in `IMAGE_INSTALL`. The game recipe explicitly requires **one** more through `RDEPENDS`. Yocto resolves the other **five** through BusyBox and shared library dependencies.

| Package | Required by | Purpose |
|---|---|---|
| `base-files` | Image recipe | Creates the standard Linux directory layout. |
| `base-passwd` | Image recipe | Provides system accounts, including `games`. |
| `busybox` | Image recipe | Supplies init, the shell and core utilities. |
| `pacman4console` | Image recipe | Installs the game and its nine levels. |
| `ncurses-terminfo-base` | `pacman4console` (explicit) | Stores terminal profiles for display and input. |
| `busybox-inittab` | BusyBox init | Configures game startup and automatic restart. |
| `update-alternatives-opkg` | BusyBox | Manages command links for BusyBox utilities. |
| `libc6` | BusyBox, Pacman, ncurses | Provides C functions for file access and timing. |
| `libncurses5` | `pacman4console` | Draws the board and handles keyboard input. |
| `libtinfo5` | ncurses | Reads the terminal profile selected by `TERM`. |

**Terminal profiles.** The game explicitly requires the data files for `xterm-256color` and `linux` because the image skips recommended packages.

**Measurement method.** Package counts were obtained from the pacman-image-`<MACHINE>`.rootfs.manifest file generated by Yocto.

## Measured artifacts

| Deployment artifact | QEMU (bytes) | Pi 4 (bytes) |
|---|---:|---:|
| Kernel | 11,205,120 (`Image`) | 5,476,032 (`zImage`) |
| Root filesystem archive (`.tar.bz2`) | 1,807,659 | 1,505,903 |
| Compressed SD-card image (`.wic.bz2`) | - | **8,420,046** |

**Measurement method.** File sizes were measured in bytes using stat -Lc '%s %n' in the deployment directory (tmp/deploy/images/<machine>/).
