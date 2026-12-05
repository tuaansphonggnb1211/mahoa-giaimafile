package com.nhom.encryptor.history;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class HistoryLoggerTest {

    @TempDir
    Path tempDir;

    private HistoryLogger logger;

    @BeforeEach
    void setUp() {
        logger = new HistoryLogger(tempDir.resolve("history.log"));
    }

    @Test
    void readAllReturnsEmptyWhenNoLogFile() throws IOException {
        assertTrue(logger.readAll().isEmpty());
    }

    @Test
    void logThenReadBack() throws IOException {
        logger.log("ENCRYPT", "abc.pdf", true, "Thanh cong");
        logger.log("DECRYPT", "abc.pdf.enc", false, "Sai mat khau");

        List<HistoryEntry> list = logger.readAll();
        assertEquals(2, list.size());
        assertEquals("ENCRYPT", list.get(0).action());
        assertTrue(list.get(0).success());
        assertEquals("abc.pdf.enc", list.get(1).fileName());
        assertFalse(list.get(1).success());
        assertEquals("Sai mat khau", list.get(1).message());
    }

    @Test
    void separatorInMessageDoesNotBreakFormat() throws IOException {
        logger.log("ENCRYPT", "a|b.txt", true, "dong 1\ndong 2 | het");
        List<HistoryEntry> list = logger.readAll();
        assertEquals(1, list.size());
        assertEquals("a/b.txt", list.get(0).fileName());
    }

    @Test
    void vietnameseTextIsPreserved() throws IOException {
        logger.log("MÃ HÓA", "báo cáo.docx", true, "Thành công");
        HistoryEntry e = logger.readAll().get(0);
        assertEquals("MÃ HÓA", e.action());
        assertEquals("báo cáo.docx", e.fileName());
    }

    @Test
    void clearRemovesHistory() throws IOException {
        logger.log("ENCRYPT", "x.txt", true, "");
        logger.clear();
        assertTrue(logger.readAll().isEmpty());
    }
}