# File Encryption/Decryption Tool (Java Swing)

Công cụ mã hóa/giải mã file bằng **Java SE chuẩn** (không thư viện ngoài), mô hình phân lớp MVC.
Thuật toán: `AES/CBC/PKCS5Padding`, `DES/CBC/PKCS5Padding` · Sinh khóa: `PBKDF2WithHmacSHA256` · Toàn vẹn: `SHA-256`.

## 1. Chạy nhanh
```bash
./build.sh                       # tạo FileEncryptionTool.jar (Windows: build.bat)
java -jar FileEncryptionTool.jar # mở giao diện
./test.sh                        # chạy 59 bài kiểm thử Console
```

## 2. Cấu trúc theo phân công (4 thành viên / 4 nhánh GitHub)

| TV | Nhánh | Package | File nguồn (`src/com/app/...`) | Test (`tests/com/app/test`) |
|---|---|---|---|---|
| 1 (Nhóm trưởng) | `feature/crypto-core` | `crypto` | `Encryptor`, `CbcEncryptor`, `AesEncryptor`, `DesEncryptor`, `EncryptorFactory`, `PasswordKeyDeriver`, `CryptoException`, `InvalidFileFormatException`, `OperationCancelledException` | `CryptoTest` |
| 2 | `feature/file-io` | `io` | `EncHeader`, `FileCryptoProcessor`, `ChecksumUtil`, `CountingInputStream`, `TaskControl` | `IoTest` |
| 3 | `feature/service-worker` | `service` | `CryptoService`, `CryptoWorker`, `HistoryLogger`, `LogEntry`, `OperationType`, `Status`, `TaskListener` | `ServiceTest` |
| 4 | `feature/swing-ui` | `ui` (+ `Main`) | `MainFrame`, `OperationPanel`, `HistoryPanel`, `InputValidator`, `Main` | `UiTest` |

Phụ thuộc giữa các package (một chiều, không vòng): `ui → service → io → crypto`.

## 3. Quy trình GitHub
```bash
git init && git add . && git commit -m "Khung dự án"
git branch -M main && git checkout -b develop
# mỗi thành viên:
git checkout -b feature/crypto-core        # TV1  (TV2: feature/file-io, TV3: feature/service-worker, TV4: feature/swing-ui)
git add src/com/app/crypto tests/com/app/test/CryptoTest.java
git commit -m "feat(crypto): AES/DES + PBKDF2" && git push -u origin feature/crypto-core
# Tuần 3: merge các nhánh feature -> develop (TV1 review); Tuần 4: develop -> main
```

## 4. Đặc tả cấu trúc file `.enc` (TV2)
| Offset | Kích thước | Nội dung |
|---|---|---|
| 0 | 4 B | Magic Bytes `46 45 4E 43` ("FENC") |
| 4 | 1 B | Phiên bản (`1`) |
| 5 | 2 B + n | Tên thuật toán (`DataOutputStream.writeUTF`), ví dụ `AES` |
| … | 1 B + 16 B | Độ dài Salt + Salt (PBKDF2, 65 536 vòng) |
| … | 1 B + 16/8 B | Độ dài IV + IV (AES 16 B, DES 8 B) |
| … | 1 B + 32 B | Độ dài + SHA-256 của file gốc |
| … | đến hết file | Dữ liệu mã hóa CBC/PKCS5Padding (ghi qua `CipherOutputStream`, buffer 8 KB) |

Luồng mã hóa: băm SHA-256 file gốc → ghi Header → mã hóa từng khối 8 KB (tiến độ: nửa đầu băm, nửa sau mã hóa).
Luồng giải mã: đọc Header (kiểm Magic, thuật toán) → PBKDF2 sinh khóa → `CipherInputStream` giải mã → so SHA-256 bằng `MessageDigest.isEqual`.

## 5. Class Diagram (TV1) — Mermaid
```mermaid
classDiagram
    class Encryptor {
        <<interface>>
        +getName() String
        +getTransformation() String
        +getKeyLengthBits() int
        +getIvLength() int
        +initCipher(opMode, key, iv) Cipher
    }
    class CbcEncryptor { <<abstract>> }
    class AesEncryptor
    class DesEncryptor
    class EncryptorFactory { +create(name) Encryptor }
    class PasswordKeyDeriver { +deriveKey(pw, salt, enc) SecretKey +randomBytes(n) byte[] }
    Encryptor <|.. CbcEncryptor
    CbcEncryptor <|-- AesEncryptor
    CbcEncryptor <|-- DesEncryptor
    EncryptorFactory ..> Encryptor
    PasswordKeyDeriver ..> Encryptor

    class FileCryptoProcessor { +encrypt() +decrypt() }
    class EncHeader
    class ChecksumUtil
    class TaskControl { <<interface>> +shouldStop() +onProgress() }
    FileCryptoProcessor ..> Encryptor
    FileCryptoProcessor ..> EncHeader
    FileCryptoProcessor ..> ChecksumUtil
    FileCryptoProcessor ..> TaskControl

    class CryptoWorker { <<SwingWorker>> }
    class CryptoService
    class HistoryLogger
    class TaskListener { <<interface>> }
    TaskControl <|.. CryptoWorker
    CryptoService --> CryptoWorker
    CryptoService --> HistoryLogger
    CryptoWorker ..> FileCryptoProcessor
    CryptoWorker ..> TaskListener

    class MainFrame
    class OperationPanel
    class HistoryPanel
    class InputValidator
    MainFrame --> OperationPanel
    MainFrame --> HistoryPanel
    OperationPanel ..> InputValidator
    OperationPanel --> CryptoService
    HistoryPanel --> CryptoService
```

## 6. Kịch bản kiểm thử tích hợp (TV4) — 7 tình huống
| # | Tình huống | Thao tác | Kết quả mong đợi | Test tự động |
|---|---|---|---|---|
| 1 | Thành công file lớn | Chọn file ~150 MB, AES, mật khẩu hợp lệ, mã hóa rồi giải mã | Thanh tiến trình 0→100 %, file khôi phục y hệt, log `SUCCESS` | `IoTest`, `ServiceTest` |
| 2 | Sai mật khẩu | Giải mã `.enc` với mật khẩu sai | "Mật khẩu không chính xác!", không để lại file xuất, log `FAILED` | `IoTest`, `ServiceTest` |
| 3 | File lạ / `.enc` bị sửa | Giải mã file `.jpg` hoặc `.enc` đã sửa byte | Báo sai định dạng / dữ liệu hỏng, log `FAILED` | `IoTest` |
| 4 | Sai thuật toán | Mã hóa AES, giải mã chọn DES | Cảnh báo thuật toán không khớp | `IoTest`, `ServiceTest` |
| 5 | Thiếu đầu vào / trùng đích | Mật khẩu trống, file 0 byte, file xuất đã tồn tại | Nhắc nhập đủ thông tin; hộp thoại xác nhận ghi đè | `UiTest` + thử tay (hộp thoại) |
| 6 | File nguồn mất | Xóa file sau khi chọn rồi bấm bắt đầu | Báo "Không tìm thấy file nguồn", không tạo file đích | `IoTest`, `ServiceTest` |
| 7 | Hủy giữa chừng | Bấm Hủy khi ~45 % | Tiến trình về 0 %, file dở bị xóa, log `CANCELLED` | `IoTest`, `ServiceTest` |

Lưu ý: DES chỉ có khóa 64-bit nên yếu hơn AES nhiều; được giữ lại theo yêu cầu đề tài.
