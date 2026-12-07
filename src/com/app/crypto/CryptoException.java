package com.app.crypto;

import javax.crypto.*;
import javax.crypto.spec.*;
import java.security.*;

// Thành viên 1 - feature/crypto-core | package com.app.crypto

/** Custom Exception: lỗi liên quan mật mã (sai mật khẩu, sai mã băm, lỗi thuật toán...). */
public class CryptoException extends Exception {
    public CryptoException(String message) { super(message); }
    public CryptoException(String message, Throwable cause) { super(message, cause); }
}
