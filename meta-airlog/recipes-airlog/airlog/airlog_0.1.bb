SUMMARY = "AirLog - Air Quality Monitoring System"
DESCRIPTION = "Layer to measure co2, ppm and humidity"
LICENSE = "CLOSED"

PV = "1.0"


SRC_URI = "git://git@github.com/wakelanaka-airlog/dashboard.git;protocol=https;branch=main \
           file://airlog.service \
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

AIRLOG_MQTT_BROKER_URL ??= ""
AIRLOG_MQTT_USERNAME ??= ""
AIRLOG_MQTT_PASSWORD ??= ""
AIRLOG_RESTAPI_URL ??= ""
AIRLOG_RESTAPI_API_KEY ??= ""

python() {
    if not (d.getVar("AIRLOG_MQTT_BROKER_URL") and
            d.getVar("AIRLOG_MQTT_USERNAME") and
            d.getVar("AIRLOG_MQTT_PASSWORD") and 
            d.getVar("AIRLOG_RESTAPI_URL") and 
            d.getVar("AIRLOG_RESTAPI_API_KEY")):
        raise bb.parse.SkipRecipe("Set AIRLOG_MQTT_BROKER_URL, AIRLOG_MQTT_USERNAME, AIRLOG_MQTT_PASSWORD, AIRLOG_RESTAPI_URL, AIRLOG_RESTAPI_API_KEY in local.conf or site.conf")
}

do_install:append() {
    install -d ${D}${sysconfdir}/airlog
    install -Dm 0644 ${UNPACKDIR}/airlog.service    ${D}${systemd_system_unitdir}/airlog.service

    cat > ${D}${sysconfdir}/airlog/airlog.env <<EOF
MQTT_BROKER_URL=${AIRLOG_MQTT_BROKER_URL}
MQTT_USERNAME=${AIRLOG_MQTT_USERNAME}
MQTT_PASSWORD=${AIRLOG_MQTT_PASSWORD}
RESTAPI_URL=${AIRLOG_RESTAPI_URL}
RESTAPI_API_KEY=${AIRLOG_RESTAPI_API_KEY}
EOF
    chmod 0600 ${D}${sysconfdir}/airlog/airlog.env
}
