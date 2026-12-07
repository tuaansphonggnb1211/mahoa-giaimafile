#!/usr/bin/env bash
# Biên dịch + đóng gói FileEncryptionTool.jar (cần JDK 11+)
set -e
cd "$(dirname "$0")"
rm -rf out && mkdir out
javac -encoding UTF-8 -d out $(find src -name '*.java')
printf 'Main-Class: com.app.Main\n' > out/manifest.txt
jar cfm FileEncryptionTool.jar out/manifest.txt -C out com
echo "Đã tạo FileEncryptionTool.jar  ->  chạy: java -jar FileEncryptionTool.jar"
