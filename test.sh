#!/usr/bin/env bash
# Biên dịch và chạy toàn bộ bộ kiểm thử (TV1..TV4)
set -e
cd "$(dirname "$0")"
rm -rf out out-test && mkdir out out-test
javac -encoding UTF-8 -d out $(find src -name '*.java')
javac -encoding UTF-8 -cp out -d out-test $(find tests -name '*.java')
java -Djava.awt.headless=true -Dfile.encoding=UTF-8 -Dstdout.encoding=UTF-8 -cp out:out-test com.app.test.AllTests
