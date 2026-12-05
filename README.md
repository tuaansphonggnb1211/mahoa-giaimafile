# Mã hóa / Giải mã File bằng Java

Bài tập lớn học phần **Lập trình Java** - Lớp D19CNPM3, Trường Đại học Điện Lực.

Ứng dụng desktop (Java Swing) mã hóa và giải mã file bằng **AES-256-GCM**.
Khóa được sinh từ mật khẩu qua **PBKDF2-HMAC-SHA256**, tính toàn vẹn kiểm tra bằng **SHA-256**.
File lớn được xử lý theo từng khối 64KB nên không tốn nhiều RAM.

## Tính năng
- Mã hóa / giải mã file bằng mật khẩu, file đầu ra có đuôi `.enc`
- Chọn nhiều file hoặc cả thư mục
- Thanh tiến trình (`JProgressBar` + `SwingWorker`), giao diện không bị treo
- Phát hiện sai mật khẩu hoặc file bị sửa/cắt cụt
- Lưu lịch sử thao tác vào `history.log`

## Yêu cầu
- JDK 17
- Maven 3.8 trở lên

## Build và chạy
    mvn package
    java -jar target/file-encryptor-1.0.jar

## Chạy test
    mvn test

## Cấu trúc mã nguồn
    src/main/java/com/nhom/encryptor/
    ├── Main.java
    ├── crypto/    Mã hóa, giải mã, SHA-256
    ├── history/   Ghi và đọc lịch sử thao tác
    └── ui/        Giao diện Swing

## Định dạng file .enc
    "EPE1" (4 byte) | salt (16) | IV gốc (12) | lặp: [cờ khối cuối (1)][độ dài (4)][dữ liệu + tag GCM]

## Thành viên
| Họ tên | MSV | Phần phụ trách |
|---|---|---|
| Phạm Tuấn Phong | 24810310267 | Lịch sử, kiểm thử, đóng gói, tài liệu |
| Lê Trí Thành | 24810310257 | Mã hóa và Hash |
| Lê Anh Quyết | 24810310285 | Xử lý hàng loạt file |
| Phạm Hoàng Anh | 24810310201 | Giao diện Swing |

## Quy ước Git
- Nhánh: `feat/<phần>-<tên>`, tạo từ `dev`
- Commit: `feat(crypto): ...`, `test(crypto): ...`, `docs(readme): ...`
- Không push thẳng vào `dev` hoặc `main`, tạo Pull Request
