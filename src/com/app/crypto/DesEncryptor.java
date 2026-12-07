package com.app.crypto;

import javax.crypto.*;
import javax.crypto.spec.*;
import java.security.*;

// Thành viên 1 - feature/crypto-core | package com.app.crypto

/** DES/CBC/PKCS5Padding, khóa 64-bit, IV 8 byte. */
public class DesEncryptor extends CbcEncryptor {
    public DesEncryptor() { super("DES", 64, 8); }
}
