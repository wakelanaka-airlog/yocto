require airlog-image.bb

SUMMARY = "Dev image for the airlog project."

IMAGE_FEATURES += "ssh-server-dropbear allow-empty-password empty-root-password allow-root-login"
