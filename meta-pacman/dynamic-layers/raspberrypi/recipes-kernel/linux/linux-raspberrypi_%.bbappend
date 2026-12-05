FILESEXTRAPATHS:prepend := "${THISDIR}/../../../../recipes-kernel/linux/files:"

SRC_URI:append:raspberrypi4 = " file://rpi-no-network.scc file://rpi-minimal-storage.scc file://optimize-size.scc"
KERNEL_FEATURES:append:raspberrypi4 = " rpi-no-network.scc rpi-minimal-storage.scc optimize-size.scc"

KERNEL_FEATURES:remove:raspberrypi4 = "cfg/fs/vfat.scc"
