#!/usr/bin/env bash
#
# install_maven.sh
# Checks whether Maven is installed. If it is, reports the version.
# If not, installs it using the system's package manager.
#
set -euo pipefail

# --- If Maven is already installed, report and exit ----------------------
if command -v mvn >/dev/null 2>&1; then
    echo "Maven is already installed: $(mvn --version | head -n 1)"
    exit 0
fi

echo "Maven is not installed. Attempting to install..."

# --- Detect privilege escalation -----------------------------------------
SUDO=""
if [ "$(id -u)" -ne 0 ]; then
    if command -v sudo >/dev/null 2>&1; then
        SUDO="sudo"
    else
        echo "Error: need root privileges to install Maven (run as root or install sudo)." >&2
        exit 1
    fi
fi

# --- Install via the available package manager ---------------------------
if command -v apt-get >/dev/null 2>&1; then          # Debian / Ubuntu
    $SUDO apt-get update
    $SUDO apt-get install -y maven
elif command -v dnf >/dev/null 2>&1; then            # Fedora / RHEL 8+
    $SUDO dnf install -y maven
elif command -v yum >/dev/null 2>&1; then            # CentOS / older RHEL
    $SUDO yum install -y maven
elif command -v pacman >/dev/null 2>&1; then         # Arch
    $SUDO pacman -Sy --noconfirm maven
elif command -v zypper >/dev/null 2>&1; then         # openSUSE
    $SUDO zypper install -y maven
elif command -v apk >/dev/null 2>&1; then            # Alpine
    $SUDO apk add maven
elif command -v brew >/dev/null 2>&1; then           # macOS (Homebrew)
    brew install maven
else
    echo "Error: no supported package manager found. Please install Maven manually." >&2
    exit 1
fi

# --- Verify ---------------------------------------------------------------
if command -v mvn >/dev/null 2>&1; then
    echo "Maven installed successfully: $(mvn --version | head -n 1)"
else
    echo "Error: Maven installation appears to have failed." >&2
    exit 1
fi
