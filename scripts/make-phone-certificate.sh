#!/bin/sh
# Makes a certificate so phones on the same Wi-Fi can open Duo Launch over https, which phone browsers need
# before they allow the microphone. It is signed by itself, so each phone shows a warning once.
# Everything goes in ~/.config/duo-launch/https, outside Git. Run it again if this computer's Wi-Fi address changes.
set -eu

dir="$HOME/.config/duo-launch/https"
mkdir -p "$dir"
chmod 700 "$dir"

if [ -z "${JAVA_HOME:-}" ]; then
  JAVA_HOME=$(/usr/libexec/java_home -v 21 2>/dev/null || true)
fi
keytool="${JAVA_HOME:+$JAVA_HOME/bin/}keytool"

# The addresses the phone may use: this computer's Wi-Fi addresses, plus its own.
names="dns:localhost,ip:127.0.0.1"
for ip in $(ifconfig 2>/dev/null | awk '/inet / && $2 != "127.0.0.1" { print $2 }'); do
  names="$names,ip:$ip"
done

# A new random password each time; the app reads it from this file.
password=$(LC_ALL=C tr -dc 'A-Za-z0-9' < /dev/urandom | head -c 32)
umask 077
rm -f "$dir/duo-launch.p12"
printf '%s' "$password" > "$dir/duo.https.password"
"$keytool" -genkeypair -alias duo-launch -keyalg RSA -keysize 2048 -validity 365 \
  -storetype PKCS12 -keystore "$dir/duo-launch.p12" -storepass "$password" \
  -dname "CN=Duo Launch on this computer" -ext "SAN=$names" >/dev/null 2>&1

echo "Made a certificate for: $(echo "$names" | sed 's/dns://g; s/ip://g; s/,/, /g')"
echo "Now start the app with:  SPRING_PROFILES_ACTIVE=phone ./mvnw spring-boot:run"
