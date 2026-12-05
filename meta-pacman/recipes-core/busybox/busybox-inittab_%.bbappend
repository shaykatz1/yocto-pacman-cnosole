SERIAL_CONSOLES = ""
SYSVINIT_ENABLED_GETTYS = ""

PACMAN_TTY:qemuarm64 = "ttyAMA0"
PACMAN_TTY:raspberrypi4 = "tty1"

PACMAN_TERM:qemuarm64 = "xterm-256color"
PACMAN_TERM:raspberrypi4 = "linux"

PACMAN_TERM_GEOMETRY = ""
PACMAN_TERM_GEOMETRY:qemuarm64 = "LINES=40 COLUMNS=80"

# No getty entries remain in our inittab.
RDEPENDS:${PN}:remove = "ttyrun"

do_install:append() {
    echo "${PACMAN_TTY}::respawn:${bindir}/env TERM=${PACMAN_TERM} ${PACMAN_TERM_GEOMETRY} ${base_bindir}/su -s /bin/sh -c 'exec ${bindir}/pacman' games" \
        >> ${D}${sysconfdir}/inittab
}
