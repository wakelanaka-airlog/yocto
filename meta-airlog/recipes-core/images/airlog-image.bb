SUMMARY = "My custom image for the airlog project."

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

EXTRA_IMAGE_FEATURES += "ssh-server-dropbear allow-empty-password empty-root-password allow-root-login"
