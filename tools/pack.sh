#!/bin/sh
# 모드를 빌드하고 dist/에 런처와 서버 묶음을 만든다. SERVER=주소 를 주면 런처에 미리 적힌다.
set -e
cd "$(dirname "$0")/.."
[ -n "$SKIP_BUILD" ] || ./gradlew :mod:build -x test --console=plain -q
P=launcher/payload; D=dist; V=$(sed -n 's/^mod_version=//p' gradle.properties); A=$(sed -n 's/^fabric_api_version=//p' gradle.properties); M=$(sed -n 's/^minecraft_version=//p' gradle.properties); L=$(sed -n 's/^loader_version=//p' gradle.properties)
rm -f $P/*.jar $P/*.json; rm -rf $D; mkdir -p $D
cp "mod/build/libs/guryong-$V.jar" $P/
curl -fsSL -o "$P/fabric-api-$A.jar" "https://maven.fabricmc.net/net/fabricmc/fabric-api/fabric-api/$(echo "$A" | sed 's/+/%2B/')/fabric-api-$(echo "$A" | sed 's/+/%2B/').jar"
curl -fsSL -o $P/fabric.json "https://meta.fabricmc.net/v2/versions/loader/$M/$L/profile/json"
printf '{"server":"%s","memory":4,"feed":"%s"}\n' "$SERVER" "$FEED" > $P/launcher.json
(cd launcher && go run github.com/tc-hib/go-winres@v0.3.3 simply --icon web/seal.png --manifest gui --product-name 구룡강호 --file-description 구룡강호 --product-version "$V" --file-version "$V" --arch amd64
 go vet ./... && go test ./...
 GOOS=windows GOARCH=amd64 CGO_ENABLED=0 go build -trimpath -ldflags "-s -w -H=windowsgui" -o ../$D/구룡강호.exe .
 for t in darwin/arm64 linux/amd64; do GOOS=${t%/*} GOARCH=${t#*/} CGO_ENABLED=0 go build -trimpath -ldflags "-s -w" -o "../$D/guryong-${t%/*}" .; done)
S=$D/guryong-server; mkdir -p "$S/mods"; cp server/* "$S/"; cp $P/*.jar "$S/mods/"
(cd $D && python3 -m zipfile -c guryong-server.zip guryong-server)
ls -la $D
