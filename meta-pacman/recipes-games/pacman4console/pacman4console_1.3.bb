SUMMARY = "Console-based Pacman game"
DESCRIPTION = "A terminal-based Pacman game using ncurses"

LICENSE = "GPL-2.0-only"
LIC_FILES_CHKSUM = "file://COPYING;md5=751419260aa954499f7abaabaa882bbe"

SRC_URI = "https://deb.debian.org/debian/pool/main/p/pacman4console/pacman4console_${PV}.orig.tar.gz \
           file://0001-Fix-build-and-install.patch \
           file://0002-Fix-game-loop-timing.patch \
           "

SRC_URI[sha256sum] = "9a5c4a96395ce4a3b26a9896343a2cdf488182da1b96374a13bf5d811679eb90"

S = "${WORKDIR}/pacman-${PV}"

DEPENDS = "ncurses"
# Terminal data is required by ncurses at runtime.
RDEPENDS:${PN} += "ncurses-terminfo-base"

EXTRA_OEMAKE = 'CC="${CC}" \
                CPPFLAGS="${CPPFLAGS}" \
                CFLAGS="${CFLAGS}" \
                LDFLAGS="${LDFLAGS}" \
                prefix="${prefix}" \
                bindir="${bindir}" \
                datarootdir="${datadir}"'

# Clean was added here because game repo contained built files for debian.
do_compile() {
    oe_runmake clean
    oe_runmake pacman
}

do_install() {
    oe_runmake DESTDIR="${D}" install-game
}

FILES:${PN} += "${datadir}/pacman"
