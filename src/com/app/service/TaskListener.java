package com.app.service;

import com.app.crypto.*;
import com.app.io.*;
import javax.swing.SwingWorker;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.concurrent.CancellationException;
import java.util.concurrent.ExecutionException;

// Thành viên 3 - feature/service-worker | package com.app.service

/** Callback về giao diện (luôn được gọi trên Event Dispatch Thread). */
public interface TaskListener {
    void onSuccess(String message);
    void onFailure(String message);
    void onCancelled(String message);
}
