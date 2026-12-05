package com.nhom.encryptor.history;

public record HistoryEntry(String time, String action, String fileName,
                           boolean success, String message) {
}