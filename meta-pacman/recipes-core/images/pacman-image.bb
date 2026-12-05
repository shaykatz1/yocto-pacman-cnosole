SUMMARY = "Minimal Linux image booting into pacman4console"

LICENSE = "MIT"

inherit core-image

IMAGE_INSTALL = "\
    base-files \
    base-passwd \
    busybox \
    pacman4console \
"

IMAGE_LINGUAS = " "

NO_RECOMMENDATIONS = "1"

# perhaps could be further minimized if we need additional size reduction.
IMAGE_ROOTFS_SIZE = "8192"

# Keep standard firmware and device trees for the BCM2711 family.
# Debug, camera-specific and legacy firmware variants are not needed.
IMAGE_BOOT_FILES:raspberrypi4 = "\
    bootfiles/start4.elf;start4.elf \
    bootfiles/fixup4.dat;fixup4.dat \
    bootfiles/config.txt;config.txt \
    bootfiles/cmdline.txt;cmdline.txt \
    bcm2711-rpi-4-b.dtb \
    bcm2711-rpi-400.dtb \
    bcm2711-rpi-cm4.dtb \
    bcm2711-rpi-cm4s.dtb \
    overlay_map.dtb;overlays/overlay_map.dtb \
    vc4-kms-v3d-pi4.dtbo;overlays/vc4-kms-v3d-pi4.dtbo \
    zImage;kernel7l.img \
"

# Use a dynamically sized boot partition for the minimal Pi image.
# This helped reduce the final RPI image significantly
WKS_FILE:raspberrypi4 = "pacman-raspberrypi4.wks"
