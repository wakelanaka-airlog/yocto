SUMMARY = "Production image for the airlog project."

LICENSE = "MIT"

inherit core-image

IMAGE_INSTALL = " \
    packagegroup-core-boot \
    ${CORE_IMAGE_EXTRA_INSTALL} \
    airlog \
    avahi-daemon \
    kernel-modules \
    airlog-pi-udev-rules \
    "

IMAGE_FEATURES += " ssh-server-dropbear allow-root-login"
IMAGE_INSTALL:append = " airlog-ssh-keys"
