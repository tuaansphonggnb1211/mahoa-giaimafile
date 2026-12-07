package com.app.crypto;

import javax.crypto.*;
import javax.crypto.spec.*;
import java.security.*;

/** Custom Exception: file không đúng định dạng .enc */
public class InvalidFileFormatException extends Exception {
    public InvalidFileFormatException(String message) { super(message); }
    public InvalidFileFormatException(String message, Throwable cause) { super(message, cause); }
}
