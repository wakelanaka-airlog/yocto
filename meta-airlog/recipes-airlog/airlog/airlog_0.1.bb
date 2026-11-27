SUMMARY = "AirLog - Air Quality Monitoring System"
DESCRIPTION = "Layer to measure co2, ppm and humidity"
LICENSE = "CLOSED"

PV = "1.0"


SRC_URI = "git://git@github.com/wakelanaka-airlog/dashboard.git;protocol=https;branch=main \
           file://airlog.service \
           file://airlog.env \
          "
SRCREV = "5798888c56665cfafa952cb989572e7114bbea36"

inherit qt6-cmake systemd

SYSTEMD_SERVICE:${PN} = "airlog.service"

EXTRA_OECMAKE += "-DBUILD_TESTING=OFF"

DEPENDS += " \
    qtdeclarative-native \
    qtcharts \
    mosquitto \
"

RDEPENDS:${PN} += " \
    qtcharts-qmlplugins \
    qtdeclarative-qmlplugins \
    ttf-jetbrains-mono-nerd-font \
    qtbase-plugins \
"

do_install:append() {
    install -Dm 0644 ${UNPACKDIR}/airlog.service    ${D}${systemd_system_unitdir}/airlog.service
    install -Dm 0644 ${UNPACKDIR}/airlog.env ${D}${sysconfdir}/airlog/airlog.env
}
