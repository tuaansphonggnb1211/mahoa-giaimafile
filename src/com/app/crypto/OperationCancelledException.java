package com.app.crypto;

import javax.crypto.*;
import javax.crypto.spec.*;
import java.security.*;

/** Custom Exception: người dùng hủy tác vụ giữa chừng */
public class OperationCancelledException extends Exception {
    public OperationCancelledException() { super("Đã hủy tác vụ"); }
}
