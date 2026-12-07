package com.app.test;

import com.app.crypto.*;

import javax.crypto.Cipher;
import javax.crypto.SecretKey;
import java.util.Arrays;

import static com.app.test.TestSupport.*;

/** Unit Test tầng mã hóa (Thành viên 1 - com.app.crypto). */
public final class CryptoTest {
    private CryptoTest() { }

    public static void run() throws Exception {
        section("TV1 - com.app.crypto");

        Encryptor aes = EncryptorFactory.create("AES");
        Encryptor des = EncryptorFactory.create("des");               // không phân biệt hoa thường
        check("AES: AES/CBC/PKCS5Padding, key 256-bit, IV 16B",
                "AES/CBC/PKCS5Padding".equals(aes.getTransformation()) && aes.getKeyLengthBits() == 256 && aes.getIvLength() == 16);
        check("DES: DES/CBC/PKCS5Padding, key 64-bit, IV 8B",
                "DES/CBC/PKCS5Padding".equals(des.getTransformation()) && des.getKeyLengthBits() == 64 && des.getIvLength() == 8);
        expect("Factory: thuật toán lạ -> CryptoException", CryptoException.class, () -> EncryptorFactory.create("RC4"));

        char[] pw = "MatKhau@123".toCharArray();
        byte[] salt = PasswordKeyDeriver.randomBytes(PasswordKeyDeriver.SALT_LENGTH);
        byte[] data = randomBytes(1000, 1);

        for (Encryptor e : new Encryptor[]{aes, des}) {
            SecretKey key = PasswordKeyDeriver.deriveKey(pw, salt, e);
            byte[] iv = PasswordKeyDeriver.randomBytes(e.getIvLength());
            byte[] ct = e.initCipher(Cipher.ENCRYPT_MODE, key, iv).doFinal(data);
            byte[] pt = e.initCipher(Cipher.DECRYPT_MODE, key, iv).doFinal(ct);
            check(e.getName() + ": mã hóa rồi giải mã khôi phục đúng dữ liệu", Arrays.equals(data, pt) && !Arrays.equals(data, ct));
            check(e.getName() + ": khóa sinh ra dài " + e.getKeyLengthBits() / 8 + " byte",
                    key.getEncoded().length == e.getKeyLengthBits() / 8);
            expect(e.getName() + ": IV sai độ dài -> CryptoException", CryptoException.class,
                    () -> e.initCipher(Cipher.ENCRYPT_MODE, key, new byte[3]));
        }

        byte[] k1 = PasswordKeyDeriver.deriveKey(pw, salt, aes).getEncoded();
        byte[] k2 = PasswordKeyDeriver.deriveKey(pw, salt, aes).getEncoded();
        byte[] k3 = PasswordKeyDeriver.deriveKey("khac".toCharArray(), salt, aes).getEncoded();
        byte[] k4 = PasswordKeyDeriver.deriveKey(pw, PasswordKeyDeriver.randomBytes(16), aes).getEncoded();
        check("PBKDF2: cùng mật khẩu + salt -> cùng khóa", Arrays.equals(k1, k2));
        check("PBKDF2: khác mật khẩu -> khác khóa", !Arrays.equals(k1, k3));
        check("PBKDF2: khác salt -> khác khóa", !Arrays.equals(k1, k4));
        check("SecureRandom: hai lần sinh Salt khác nhau",
                !Arrays.equals(PasswordKeyDeriver.randomBytes(16), PasswordKeyDeriver.randomBytes(16)));
    }
}
