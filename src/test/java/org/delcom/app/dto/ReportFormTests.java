package org.delcom.app.dto;

import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.web.multipart.MultipartFile;

import static org.junit.jupiter.api.Assertions.*;

class ReportFormTest {

    // --- 1. TEST GETTERS & SETTERS (Dasar) ---
    @Test
    void testGettersAndSetters() {
        ReportForm form = new ReportForm();
        
        form.setLocation("Gedung 9");
        form.setRoomName("911");
        form.setDescription("Lampu Mati");
        form.setRemovePhoto(true);
        
        MultipartFile file = new MockMultipartFile("file", "test.jpg", "image/jpeg", "content".getBytes());
        form.setEvidencePhoto(file);

        assertEquals("Gedung 9", form.getLocation());
        assertEquals("911", form.getRoomName());
        assertEquals("Lampu Mati", form.getDescription());
        assertTrue(form.isRemovePhoto());
        assertEquals(file, form.getEvidencePhoto());
    }

    // --- 2. TEST isPhotoEmpty (Menghijaukan Logika OR) ---
    @Test
    void testIsPhotoEmpty() {
        ReportForm form = new ReportForm();

        // Case 1: Null -> True
        form.setEvidencePhoto(null);
        assertTrue(form.isPhotoEmpty());

        // Case 2: Empty File (0 byte) -> True
        MultipartFile emptyFile = new MockMultipartFile("file", new byte[0]);
        form.setEvidencePhoto(emptyFile);
        assertTrue(form.isPhotoEmpty());

        // Case 3: Valid File -> False
        MultipartFile validFile = new MockMultipartFile("file", "content".getBytes());
        form.setEvidencePhoto(validFile);
        assertFalse(form.isPhotoEmpty());
    }

    // --- 3. TEST isValidImage (Menghijaukan Validasi Format) ---
    @Test
    void testIsValidImage() {
        ReportForm form = new ReportForm();

        // Case 1: Foto Kosong -> False
        form.setEvidencePhoto(null);
        assertFalse(form.isValidImage());

        // Case 2: Content Type NULL -> False
        MultipartFile nullTypeFile = new MockMultipartFile("file", "test", null, "content".getBytes());
        form.setEvidencePhoto(nullTypeFile);
        assertFalse(form.isValidImage());

        // Case 3: Format Salah (PDF) -> False
        MultipartFile pdfFile = new MockMultipartFile("file", "test.pdf", "application/pdf", "content".getBytes());
        form.setEvidencePhoto(pdfFile);
        assertFalse(form.isValidImage());

        // Case 4: Format Benar (JPEG) -> True
        MultipartFile jpegFile = new MockMultipartFile("file", "test.jpg", "image/jpeg", "content".getBytes());
        form.setEvidencePhoto(jpegFile);
        assertTrue(form.isValidImage());

        // Case 5: Format Benar (PNG) -> True (Menghijaukan kondisi OR kedua)
        MultipartFile pngFile = new MockMultipartFile("file", "test.png", "image/png", "content".getBytes());
        form.setEvidencePhoto(pngFile);
        assertTrue(form.isValidImage());

        // Case 6: Format Benar (JPG/image/jpg) -> True (Menghijaukan kondisi OR ketiga)
        // Kadang browser kirim "image/jpg" bukan "image/jpeg"
        MultipartFile jpgFile = new MockMultipartFile("file", "test.jpg", "image/jpg", "content".getBytes());
        form.setEvidencePhoto(jpgFile);
        assertTrue(form.isValidImage());
    }

    // --- 4. TEST isSizeValid (Menghijaukan Validasi Ukuran) ---
    @Test
    void testIsSizeValid() {
        ReportForm form = new ReportForm();
        long maxSize = 100; // 100 bytes

        // Case 1: Foto Null -> False
        form.setEvidencePhoto(null);
        assertFalse(form.isSizeValid(maxSize));

        // Case 2: Foto Kebesaran -> False
        // Buat file 101 bytes
        MultipartFile bigFile = new MockMultipartFile("file", "big", "text/plain", new byte[101]);
        form.setEvidencePhoto(bigFile);
        assertFalse(form.isSizeValid(maxSize));

        // Case 3: Foto Pas/Kecil -> True
        // Buat file 50 bytes
        MultipartFile smallFile = new MockMultipartFile("file", "small", "text/plain", new byte[50]);
        form.setEvidencePhoto(smallFile);
        assertTrue(form.isSizeValid(maxSize));
    }
}