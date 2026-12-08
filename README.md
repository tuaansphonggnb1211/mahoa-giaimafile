# Công cụ Mã hóa & Giải mã File (File Encryption Tool) - D19CNPM3 EPU

Đề tài Bài tập lớn học phần **Lập trình Java**
Giảng viên hướng dẫn: **TS. Hoàng Xuân Hiển**
Khoa Điện toán và Công nghệ số năng lượng - Trường Đại học Điện Lực (EPU)

---

## 1. Giới thiệu dự án

Ứng dụng máy tính để bàn (Desktop Application) xây dựng bằng **Java Swing**, chỉ sử dụng **thư viện chuẩn Java SE** (không phụ thuộc thư viện ngoài). Ứng dụng cho phép mã hóa một tệp bất kỳ thành tệp định dạng riêng `.enc` và giải mã khôi phục tệp gốc bằng mật khẩu.

Điểm nổi bật:

- Mã hóa **AES-256** và **DES** (chế độ CBC, PKCS5Padding).
- Sinh khóa từ mật khẩu bằng **PBKDF2WithHmacSHA256** (65 536 vòng lặp), Salt và IV sinh ngẫu nhiên cho từng lần mã hóa.
- Kiểm tra toàn vẹn bằng **SHA-256**, phát hiện sai mật khẩu hoặc tệp bị hỏng.
- Xử lý tệp dung lượng lớn theo luồng đệm **8 KB**, không nạp cả tệp vào RAM (đã kiểm thử tệp 150 MB với heap 64 MB).
- Chạy nền bằng **SwingWorker**, có thanh tiến trình và nút **Hủy** giữa chừng.
- Ghi **nhật ký hoạt động** ra tệp CSV và hiển thị trên bảng lịch sử.

### Nhóm sinh viên thực hiện (D19CNPM3):

| STT | Họ và tên | MSV | Nhánh GitHub | Phụ trách |
|---|---|---|---|---|
| 1 | **Phạm Tuấn Phong** | 24810310267 | `feature/crypto-core` | Nhóm trưởng. Kiến trúc MVC, interface `Encryptor`, Custom Exception, AES/DES, PBKDF2 (package `crypto`); quản lý repository GitHub, vẽ sơ đồ lớp |
| 2 | **Lê Anh Quyết** | 24810310285 | `feature/file-io` | Cấu trúc Header `.enc`, đọc/ghi luồng tệp lớn buffer 8 KB, tính và đối chiếu SHA-256 (package `io`) |
| 3 | **Phạm Hoàng Anh** | 24810310201 | `feature/service-worker` | Lớp Service, `CryptoWorker` (SwingWorker), tiến độ và hủy tác vụ, nhật ký CSV (package `service`) |
| 4 | **Lê Trí Thành** | 24810310257 | `feature/swing-ui` | Giao diện Swing 3 tab, kiểm tra đầu vào, cảnh báo ghi đè (package `ui`); kiểm thử tích hợp, đóng gói `.jar` |

---

## 2. Cấu trúc mã nguồn

```
mahoa_giaimafile/
├── src/com/app/
│   ├── Main.java                      # Điểm khởi chạy (Main-Class của .jar), mở MainFrame trên EDT
│   ├── crypto/                        # Thuật toán & sinh khóa (TV1)
│   │   ├── Encryptor.java             #   Interface chiến lược (Strategy)
│   │   ├── CbcEncryptor.java          #   Lớp trừu tượng dùng chung cho CBC + PKCS5Padding
│   │   ├── AesEncryptor.java          #   AES: khóa 256-bit, IV 16 byte
│   │   ├── DesEncryptor.java          #   DES: khóa 64-bit, IV 8 byte
│   │   ├── EncryptorFactory.java      #   Tạo Encryptor theo tên thuật toán
│   │   ├── PasswordKeyDeriver.java    #   PBKDF2WithHmacSHA256, Salt/IV ngẫu nhiên
│   │   └── *Exception.java            #   CryptoException, InvalidFileFormatException, OperationCancelledException
│   ├── io/                            # Đọc/ghi luồng & toàn vẹn (TV2)
│   │   ├── EncHeader.java             #   Header tệp .enc
│   │   ├── FileCryptoProcessor.java   #   encrypt() / decrypt() theo khối 8 KB
│   │   ├── ChecksumUtil.java          #   SHA-256 và đối chiếu bằng MessageDigest.isEqual()
│   │   ├── CountingInputStream.java   #   Đếm byte đã đọc để tính tiến độ
│   │   └── TaskControl.java           #   Cầu nối hủy tác vụ / báo tiến độ
│   ├── service/                       # Tác vụ nền & nhật ký (TV3)
│   │   ├── CryptoService.java         #   Façade cho giao diện
│   │   ├── CryptoWorker.java          #   SwingWorker chạy nền
│   │   ├── HistoryLogger.java         #   Ghi/đọc/xóa nhật ký CSV
│   │   └── LogEntry, OperationType, Status, TaskListener
│   └── ui/                            # Giao diện Swing (TV4)
│       ├── MainFrame.java             #   JFrame + JTabbedPane (Mã hóa / Giải mã / Lịch sử)
│       ├── OperationPanel.java        #   Panel dùng chung cho tab Mã hóa và Giải mã
│       ├── HistoryPanel.java          #   JTable lịch sử
│       └── InputValidator.java        #   Kiểm tra đầu vào
├── tests/com/app/test/                # CryptoTest, IoTest, ServiceTest, UiTest, TestSupport, AllTests
├── build.sh / build.bat               # Biên dịch + đóng gói FileEncryptionTool.jar
├── test.sh                            # Biên dịch và chạy toàn bộ kiểm thử
├── .gitignore                         # Chặn out/, out-test/, *.class, *.jar
└── README.md
```

Phụ thuộc giữa các package (một chiều, không vòng): `ui → service → io → crypto`.

---

## 3. Hướng dẫn biên dịch và chạy chương trình

### Yêu cầu môi trường

- Java Development Kit (JDK) **11 trở lên** (đã kiểm tra với JDK 17).
- `javac` và `java` có trong biến môi trường `PATH`. Kiểm tra bằng `javac -version`.

### Windows (PowerShell / Command Prompt)

```powershell
# 1. Biên dịch và đóng gói FileEncryptionTool.jar
.\build.bat

# 2. Mở giao diện
java -jar FileEncryptionTool.jar
```

Chạy bộ kiểm thử trên Windows (không cần cài WSL/Git Bash):

```powershell
if (Test-Path out-test) { Remove-Item out-test -Recurse -Force }
New-Item -ItemType Directory out-test | Out-Null
(Get-ChildItem tests -Recurse -Filter *.java).FullName | Set-Content -Encoding ascii tests.txt
javac -encoding UTF-8 -cp out -d out-test "@tests.txt"
Remove-Item tests.txt
java "-Djava.awt.headless=true" "-Dfile.encoding=UTF-8" -cp "out;out-test" com.app.test.AllTests
```

> Lệnh trên cần thư mục `out` đã được tạo bởi `build.bat`.

### Linux / macOS

```bash
./build.sh                         # tạo FileEncryptionTool.jar
java -jar FileEncryptionTool.jar   # mở giao diện
./test.sh                          # biên dịch và chạy 59 kiểm thử
```

Nếu script mất quyền thực thi (do tải qua web), chạy bằng `bash build.sh` và `bash test.sh`.

### Tải file `.jar` dựng sẵn

File `FileEncryptionTool.jar` bị `.gitignore` chặn nên không nằm trong mã nguồn. Có thể tải ở mục **Releases** của repository.

---

## 4. Hướng dẫn sử dụng

1. **Tab Mã hóa:** bấm **Chọn file...**, chọn thuật toán **AES** hoặc **DES**, nhập mật khẩu và nhập lại mật khẩu, bấm **Bắt đầu mã hóa**. Tệp xuất được tự đặt tên `<tên tệp>.enc`.
2. **Tab Giải mã:** chọn tệp `.enc`, chọn **đúng thuật toán đã dùng khi mã hóa**, nhập mật khẩu, bấm **Bắt đầu giải mã**. Tệp xuất được tự gợi ý bằng cách bỏ đuôi `.enc`.
3. **Tab Lịch sử:** xem nhật ký các thao tác (xanh: thành công, đỏ: thất bại, cam: đã hủy), **Làm mới** hoặc **Xóa lịch sử**.
4. Trong lúc tác vụ chạy, các ô nhập bị khóa, chỉ nút **Hủy** hoạt động. Hủy giữa chừng sẽ xóa tệp xuất đang ghi dở.

Tệp nhật ký được lưu tại `<thư mục người dùng>/FileEncryptionTool/history_log.csv` (UTF-8, gồm các cột Time, File, Operation, Algorithm, SizeBytes, Status).

---

## 5. Các tính năng cốt lõi đã hoàn thiện

1. **Mã hóa & giải mã đối xứng:** AES-256/CBC/PKCS5Padding và DES/CBC/PKCS5Padding bằng `javax.crypto.Cipher`; thiết kế theo Strategy Pattern, thêm thuật toán mới chỉ cần thêm một lớp `Encryptor`.
2. **Sinh khóa an toàn:** PBKDF2WithHmacSHA256, 65 536 vòng, Salt 16 byte và IV ngẫu nhiên bằng `SecureRandom`, lưu trong Header; mật khẩu dạng `char[]` được ghi đè bằng `\0` ngay sau khi dùng.
3. **Kiểm tra toàn vẹn:** SHA-256 của tệp gốc lưu trong Header, đối chiếu sau khi giải mã bằng `MessageDigest.isEqual()`.
4. **Xử lý tệp lớn:** `CipherInputStream`/`CipherOutputStream`, buffer 8 KB, `try-with-resources`.
5. **Đa luồng & tiến độ:** `SwingWorker`, `JProgressBar` (nửa đầu băm SHA-256, nửa sau mã hóa), hủy tác vụ bằng `cancel(true)`.
6. **Kiểm tra đầu vào:** chặn chưa chọn tệp, mật khẩu trống, mật khẩu xác nhận không khớp, tệp 0 byte, nguồn trùng đích; hỏi xác nhận khi tệp đích đã tồn tại.
7. **Xử lý ngoại lệ 3 tầng:** `ui` chặn đầu vào sai, `crypto`/`io` ném ngoại lệ có nghĩa và tự dọn tệp dở, `service` đổi ngoại lệ thành thông báo tiếng Việt; ứng dụng không thoát đột ngột.
8. **Nhật ký hoạt động:** ghi bằng `BufferedWriter`, đọc bằng `BufferedReader`, hiển thị `JTable` có sắp xếp theo cột.

---

## 6. Đặc tả cấu trúc tệp `.enc`

| Thứ tự | Kích thước | Nội dung |
|---|---|---|
| 1 | 4 byte | Magic Bytes `46 45 4E 43` ("FENC") |
| 2 | 1 byte | Phiên bản định dạng (`1`) |
| 3 | 2 byte + n | Tên thuật toán (`writeUTF`), ví dụ `AES`, `DES` |
| 4 | 1 + 16 byte | Độ dài Salt và Salt dùng cho PBKDF2 |
| 5 | 1 + 16 (AES) hoặc 8 (DES) byte | Độ dài IV và IV |
| 6 | 1 + 32 byte | Độ dài và SHA-256 của tệp gốc |
| 7 | đến hết tệp | Dữ liệu mã hóa CBC/PKCS5Padding (ghi qua `CipherOutputStream`, buffer 8 KB) |

Header của AES dài 77 byte, của DES dài 69 byte.

---

## 7. Kiểm thử

Kết quả lần chạy cuối: **59 kiểm thử đạt, 0 thất bại** (bộ kiểm thử Console, không dùng JUnit).

| Thành viên / package | Tệp kiểm thử | Số test | Nội dung chính |
|---|---|---|---|
| Pham Tuan Phong - `crypto` | `CryptoTest` | 13 | Tham số AES/DES, Factory, round-trip, PBKDF2, Salt ngẫu nhiên |
| le Anh Quyet - `io` | `IoTest` | 23 | Header, SHA-256, round-trip, sai mật khẩu, tệp lạ/bị sửa, hủy giữa chừng |
| Pham Hoang Anh - `service` | `ServiceTest` | 13 | CSV, ghi/đọc/xóa log, `CryptoWorker` các trạng thái SUCCESS/FAILED/CANCELLED |
| Le Tri Thanh - `ui` | `UiTest` | 10 | Các quy tắc của `InputValidator` |
| **Tổng** | | **59** | |

### Kịch bản kiểm thử tích hợp trên giao diện (7 tình huống)

| # | Tình huống | Kết quả mong đợi |
|---|---|---|
| 1 | Mã hóa rồi giải mã thành công tệp lớn (~150 MB) | Tiến trình 0 → 100%, tệp khôi phục y hệt, log `SUCCESS` |
| 2 | Giải mã sai mật khẩu | "Mật khẩu không chính xác!", không để lại tệp xuất, log `FAILED` |
| 3 | Giải mã tệp lạ (`.jpg`) hoặc tệp `.enc` bị sửa | Báo sai định dạng hoặc dữ liệu hỏng, log `FAILED` |
| 4 | Mã hóa AES nhưng giải mã chọn DES | Cảnh báo thuật toán không khớp |
| 5 | Mật khẩu trống, tệp 0 byte, tệp đích đã tồn tại | Cảnh báo nhập đủ thông tin; hộp thoại xác nhận ghi đè |
| 6 | Tệp nguồn bị xóa trước khi bấm bắt đầu | "Không tìm thấy file nguồn", không tạo tệp đích |
| 7 | Bấm Hủy giữa chừng (~45%) | "Đã hủy tác vụ", xóa tệp dở, log `CANCELLED` |

### Hiệu năng (tệp 150 MB, heap giới hạn 64 MB)

| Thuật toán | Kích thước `.enc` (byte) | Mã hóa | Giải mã | Tệp khôi phục |
|---|---|---|---|---|
| AES-256/CBC | 157 286 493 | 0,74 giây | 0,40 giây | Trùng khớp SHA-256 |
| DES/CBC | 157 286 477 | 2,78 giây | 3,16 giây | Trùng khớp SHA-256 |

Số liệu đo trên máy ảo của nhóm, chỉ mang tính tham khảo.

---

## 8. Quy trình làm việc nhóm trên GitHub

- `main`: chỉ chứa mã đã chạy ổn định. `develop`: nhánh tích hợp. Mỗi thành viên làm trên nhánh `feature/...` riêng, tạo Pull Request vào `develop` để Nhóm trưởng xem xét.
- Thứ tự merge vào `develop` (theo chiều phụ thuộc): `crypto-core` → `file-io` → `service-worker` → `swing-ui`.
- Sau khi build và test đạt trên `develop`, tạo Pull Request `develop` → `main`.

```bash
git checkout develop && git pull
git checkout -b feature/<ten-nhanh>
git add src tests
git commit -m "feat(<package>): <mo ta>"
git push -u origin feature/<ten-nhanh>
```

---

## 9. Hạn chế và hướng phát triển

**Hạn chế:**

- Mỗi lần chỉ xử lý một tệp, chưa hỗ trợ mã hóa thư mục hoặc nhiều tệp cùng lúc.
- Mã băm SHA-256 nằm trong Header (không được mã hóa) và CBC không có xác thực, nên chỉ phát hiện hỏng dữ liệu ngẫu nhiên và sai mật khẩu, chưa chống được việc cố ý sửa cả dữ liệu lẫn mã băm.
- **DES có khóa ngắn (64-bit), không còn an toàn**; được giữ lại theo yêu cầu đề tài để minh họa Strategy Pattern và so sánh hai thuật toán. Không dùng DES để bảo vệ dữ liệu thật.
- Chưa có kiểm tra độ mạnh mật khẩu.

**Hướng phát triển:**

- Chuyển sang chế độ mã hóa có xác thực (AES-GCM) hoặc bổ sung HMAC.
- Hỗ trợ mã hóa thư mục, kéo-thả tệp, hàng đợi nhiều tác vụ.
- Mã hóa bất đối xứng (RSA), lưu khóa trong KeyStore, xóa an toàn tệp gốc sau khi mã hóa.
- Đóng gói trình cài đặt bằng `jpac
