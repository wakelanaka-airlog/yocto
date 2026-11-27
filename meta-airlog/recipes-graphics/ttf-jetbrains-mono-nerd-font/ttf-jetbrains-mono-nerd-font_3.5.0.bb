SUMMARY = "JetBrains Mono Nerd Font (Mono variant), patched with icon glyphs"
DESCRIPTION = "The fixed-width 'Mono' variant of JetBrains Mono, patched by \
the Nerd Fonts project - used by dashboard's Theme.fontMono (see \
dashboard/src/Theme.qml)."
HOMEPAGE = "https://github.com/ryanoasis/nerd-fonts"
LICENSE = "CLOSED"
LIC_FILES_CHKSUM = "file://README.md;md5=d54ec47108c8fd9465fe5dafb1a7ccc4"

SRC_URI = "https://github.com/ryanoasis/nerd-fonts/releases/download/v${PV}/JetBrainsMono.tar.xz"
SRC_URI[sha256sum] = "0227b220360a6f819b9ead92343e8112b34733054782561af50cfba1e8afab63"

S = "${UNPACKDIR}"

inherit fontcache
RDEPENDS:${PN} += "fontconfig"

do_install() {
    install -d ${D}${datadir}/fonts/truetype/
    install -m 0644 ${UNPACKDIR}/JetBrainsMonoNerdFontMono-Regular.ttf ${D}${datadir}/fonts/truetype/
    install -m 0644 ${UNPACKDIR}/JetBrainsMonoNerdFontMono-SemiBold.ttf ${D}${datadir}/fonts/truetype/
    install -m 0644 ${UNPACKDIR}/JetBrainsMonoNerdFontMono-Bold.ttf ${D}${datadir}/fonts/truetype/
}

FILES:${PN} = "${datadir}/fonts/truetype/*"
