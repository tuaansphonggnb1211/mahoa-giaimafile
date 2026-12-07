package com.app.crypto;

import javax.crypto.*;
import javax.crypto.spec.*;
import java.security.*;

// Thành viên 1 - feature/crypto-core | package com.app.crypto

/** Custom Exception: file không đúng định dạng .enc (sai Magic Bytes, header hỏng, sai thuật toán). */
public class InvalidFileFormatException extends Exception {
    public InvalidFileFormatException(String message) { super(message); }
    public InvalidFileFormatException(String message, Throwable cause) { super(message, cause); }
}
