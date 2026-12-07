package com.app.crypto;

import javax.crypto.*;
import javax.crypto.spec.*;
import java.security.*;

// Thành viên 1 - feature/crypto-core | package com.app.crypto

/** AES/CBC/PKCS5Padding, khóa 256-bit, IV 16 byte. */
public class AesEncryptor extends CbcEncryptor {
    public AesEncryptor() { super("AES", 256, 16); }
}
