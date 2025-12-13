package org.delcom.app.services;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.io.TempDir;
import org.mockito.InjectMocks;
import org.mockito.MockedStatic;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.util.ReflectionTestUtils;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mockStatic;

@ExtendWith(MockitoExtension.class)
class FileStorageServiceTest {

    @InjectMocks
    private FileStorageService service;

    // --- 1. TEST STORE FILE (Upload) ---
    
    @Test
    void testStoreFile_Success(@TempDir Path tempDir) throws IOException {
        // Set uploadDir ke folder temporary JUnit (pasti ada)
        ReflectionTestUtils.setField(service, "uploadDir", tempDir.toString());

        MockMultipartFile file = new MockMultipartFile("file", "test.jpg", "image/jpeg", "content".getBytes());
        
        String filename = service.storeFile(file);

        assertNotNull(filename);
        assertTrue(filename.contains("evidence_"));
        assertTrue(filename.contains(".jpg"));
        
        // Pastikan file benar-benar tersimpan
        assertTrue(Files.exists(tempDir.resolve(filename)));
    }

    @Test
    void testStoreFile_CreateDir_IfNotExists(@TempDir Path tempDir) throws IOException {
        // Skenario: Folder upload belum ada -> Harus createDirectories
        Path nonExistentDir = tempDir.resolve("uploads");
        ReflectionTestUtils.setField(service, "uploadDir", nonExistentDir.toString());

        MockMultipartFile file = new MockMultipartFile("file", "test.png", "image/png", "content".getBytes());
        
        service.storeFile(file);

        // Verifikasi folder berhasil dibuat
        assertTrue(Files.exists(nonExistentDir));
    }

    @Test
    void testStoreFile_NoExtension(@TempDir Path tempDir) throws IOException {
        ReflectionTestUtils.setField(service, "uploadDir", tempDir.toString());
        
        // File tanpa ekstensi
        MockMultipartFile file = new MockMultipartFile("file", "testfile", "text/plain", "content".getBytes());
        
        String filename = service.storeFile(file);
        
        assertFalse(filename.endsWith(".")); // Pastikan tidak ada titik gantung
    }

    // --- 2. TEST DELETE FILE ---

    @Test
    void testDeleteFile_Success(@TempDir Path tempDir) throws IOException {
        ReflectionTestUtils.setField(service, "uploadDir", tempDir.toString());

        // Buat file dummy dulu
        Path filePath = tempDir.resolve("fileToDelete.txt");
        Files.createFile(filePath);

        boolean result = service.deleteFile("fileToDelete.txt");
        
        assertTrue(result); // Harus sukses hapus
        assertFalse(Files.exists(filePath)); // File harus hilang
    }

    @Test
    void testDeleteFile_NullOrEmpty() {
        assertFalse(service.deleteFile(null));
        assertFalse(service.deleteFile(""));
    }

    @Test
    void testDeleteFile_Exception(@TempDir Path tempDir) {
        ReflectionTestUtils.setField(service, "uploadDir", tempDir.toString());

        // Simulasi Error IO saat delete
        try (MockedStatic<Files> mockedFiles = mockStatic(Files.class)) {
            mockedFiles.when(() -> Files.deleteIfExists(any())).thenThrow(new IOException("Disk Error"));
            
            boolean result = service.deleteFile("anyfile.txt");
            assertFalse(result); // Masuk catch -> return false
        }
    }

    // --- 3. TEST LOAD FILE ---

    @Test
    void testLoadFile(@TempDir Path tempDir) {
        ReflectionTestUtils.setField(service, "uploadDir", tempDir.toString());
        
        Path path = service.loadFile("image.jpg");
        
        assertNotNull(path);
        assertEquals(tempDir.resolve("image.jpg"), path);
    }
}