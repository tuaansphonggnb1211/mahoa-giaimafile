package com.app.crypto;

import javax.crypto.*;
import javax.crypto.spec.*;
import java.security.*;

// Thành viên 1 - feature/crypto-core | package com.app.crypto

/** Custom Exception: người dùng hủy tác vụ giữa chừng. */
public class OperationCancelledException extends Exception {
    public OperationCancelledException() { super("Đã hủy tác vụ"); }
}
