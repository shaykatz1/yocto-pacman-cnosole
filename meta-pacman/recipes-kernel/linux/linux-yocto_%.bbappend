FILESEXTRAPATHS:prepend := "${THISDIR}/files:"

SRC_URI:append:qemuarm64 = " file://no-network.scc file://minimal-storage.scc file://serial-console-only.scc file://optimize-size.scc"

KERNEL_FEATURES:append:qemuarm64 = " no-network.scc minimal-storage.scc serial-console-only.scc optimize-size.scc"

KERNEL_FEATURES:remove:qemuarm64 = " \
    features/nfsd/nfsd-enable.scc \
    features/netfilter/netfilter.scc \
    cfg/net/mdio.scc \
    features/drm-bochs/drm-bochs.scc \
"
