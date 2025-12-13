package org.delcom.app.services;

import org.delcom.app.dto.ReportForm;
import org.delcom.app.dto.ReportStatsDTO;
import org.delcom.app.entities.Report;
import org.delcom.app.entities.User;
import org.delcom.app.repositories.NotificationRepository;
import org.delcom.app.repositories.ReportRepository;
import org.delcom.app.repositories.UserRepository;
import org.delcom.app.utils.ConstUtil;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ReportServiceTest {

    @Mock private ReportRepository reportRepository;
    @Mock private UserRepository userRepository;
    @Mock private FileStorageService fileStorageService;
    @Mock private NotificationRepository notificationRepository;

    @InjectMocks
    private ReportService reportService;

    // --- 1. CREATE REPORT ---

    @Test
    void testCreateReport_Success() throws IOException {
        UUID userId = UUID.randomUUID();
        User user = new User(); user.setId(userId);
        
        ReportForm form = new ReportForm();
        form.setDescription("Rusak");
        form.setLocation("Gedung A");
        form.setRoomName("101");
        form.setEvidencePhoto(mock(MultipartFile.class));

        when(userRepository.findById(userId)).thenReturn(Optional.of(user));
        when(fileStorageService.storeFile(any())).thenReturn("img.jpg");
        when(reportRepository.save(any(Report.class))).thenAnswer(i -> i.getArgument(0));

        Report result = reportService.createReport(form, userId);

        assertEquals("Gedung A, Ruangan: 101", result.getLocation());
        assertEquals("img.jpg", result.getEvidencePhotoUrl());
    }

    @Test
    void testCreateReport_UserNotFound() {
        UUID userId = UUID.randomUUID();
        ReportForm form = new ReportForm();
        when(userRepository.findById(userId)).thenReturn(Optional.empty());

        assertThrows(RuntimeException.class, () -> reportService.createReport(form, userId));
    }

    // --- 2. EDIT REPORT (Skenario Lengkap untuk Menghijaukan Baris 96) ---

    @Test
    void testEditReport_Success_NewPhoto() throws IOException {
        // Case: Foto TIDAK Null dan TIDAK Empty -> Upload
        UUID reportId = UUID.randomUUID();
        UUID userId = UUID.randomUUID();
        User user = new User(); user.setId(userId);

        Report report = new Report();
        report.setReporter(user);
        report.setStatus(ConstUtil.STATUS_PENDING);

        MultipartFile newFile = mock(MultipartFile.class);
        when(newFile.isEmpty()).thenReturn(false); // File Valid

        ReportForm form = new ReportForm();
        form.setLocation("Loc"); form.setRoomName("1"); form.setDescription("D");
        form.setEvidencePhoto(newFile);

        when(reportRepository.findById(reportId)).thenReturn(Optional.of(report));
        when(fileStorageService.storeFile(newFile)).thenReturn("new.jpg");

        reportService.editReport(reportId, form, userId);

        assertEquals("new.jpg", report.getEvidencePhotoUrl());
    }

    @Test
    void testEditReport_NoPhotoChange_Null() throws IOException {
        // Case: Foto NULL -> Tidak Upload (Menghijaukan kondisi pertama IF)
        UUID reportId = UUID.randomUUID();
        UUID userId = UUID.randomUUID();
        User user = new User(); user.setId(userId);

        Report report = new Report();
        report.setReporter(user);
        report.setStatus(ConstUtil.STATUS_PENDING);
        report.setEvidencePhotoUrl("old.jpg");

        ReportForm form = new ReportForm();
        form.setLocation("Loc"); form.setRoomName("1"); form.setDescription("D");
        form.setEvidencePhoto(null); // NULL

        when(reportRepository.findById(reportId)).thenReturn(Optional.of(report));

        reportService.editReport(reportId, form, userId);

        // Foto tidak berubah
        assertEquals("old.jpg", report.getEvidencePhotoUrl());
        verify(fileStorageService, never()).storeFile(any());
    }

    @Test
    void testEditReport_NoPhotoChange_Empty() throws IOException {
        // Case: Foto ADA tapi EMPTY (0 byte) -> Tidak Upload (Menghijaukan kondisi kedua IF)
        // INI PENTING UNTUK MENGHILANGKAN WARNA KUNING
        UUID reportId = UUID.randomUUID();
        UUID userId = UUID.randomUUID();
        User user = new User(); user.setId(userId);

        Report report = new Report();
        report.setReporter(user);
        report.setStatus(ConstUtil.STATUS_PENDING);
        report.setEvidencePhotoUrl("old.jpg");

        MultipartFile emptyFile = mock(MultipartFile.class);
        when(emptyFile.isEmpty()).thenReturn(true); // KOSONG

        ReportForm form = new ReportForm();
        form.setLocation("Loc"); form.setRoomName("1"); form.setDescription("D");
        form.setEvidencePhoto(emptyFile); // Ada objeknya, tapi kosong

        when(reportRepository.findById(reportId)).thenReturn(Optional.of(report));

        reportService.editReport(reportId, form, userId);

        // Foto tidak berubah
        assertEquals("old.jpg", report.getEvidencePhotoUrl());
        verify(fileStorageService, never()).storeFile(any());
    }

    @Test
    void testEditReport_RemovePhoto() throws IOException {
        // Case: Hapus Foto
        UUID reportId = UUID.randomUUID();
        UUID userId = UUID.randomUUID();
        User user = new User(); user.setId(userId);

        Report report = new Report();
        report.setReporter(user);
        report.setStatus(ConstUtil.STATUS_PENDING);
        report.setEvidencePhotoUrl("old.jpg");

        ReportForm form = new ReportForm();
        form.setLocation("Loc"); form.setRoomName("1"); form.setDescription("D");
        form.setRemovePhoto(true); // TRUE

        when(reportRepository.findById(reportId)).thenReturn(Optional.of(report));

        reportService.editReport(reportId, form, userId);

        assertNull(report.getEvidencePhotoUrl());
    }

    @Test
    void testEditReport_Fail_NotOwner() {
        UUID reportId = UUID.randomUUID();
        UUID hackerId = UUID.randomUUID();
        User owner = new User(); owner.setId(UUID.randomUUID());
        
        Report report = new Report();
        report.setReporter(owner);

        when(reportRepository.findById(reportId)).thenReturn(Optional.of(report));

        assertThrows(RuntimeException.class, () -> 
            reportService.editReport(reportId, new ReportForm(), hackerId));
    }

    @Test
    void testEditReport_Fail_NotPending() {
        UUID reportId = UUID.randomUUID();
        UUID userId = UUID.randomUUID();
        User user = new User(); user.setId(userId);
        
        Report report = new Report();
        report.setReporter(user);
        report.setStatus(ConstUtil.STATUS_IN_PROGRESS);

        when(reportRepository.findById(reportId)).thenReturn(Optional.of(report));

        assertThrows(RuntimeException.class, () -> 
            reportService.editReport(reportId, new ReportForm(), userId));
    }

    // --- 3. RATING ---

    @Test
    void testGiveRating_Success() {
        UUID reportId = UUID.randomUUID();
        Report report = new Report();
        report.setStatus(ConstUtil.STATUS_DONE);

        when(reportRepository.findById(reportId)).thenReturn(Optional.of(report));

        reportService.giveRating(reportId, 5, "Good");

        assertEquals(5, report.getRating());
        verify(reportRepository).save(report);
    }

    @Test
    void testGiveRating_Fail_NotDone() {
        UUID reportId = UUID.randomUUID();
        Report report = new Report();
        report.setStatus(ConstUtil.STATUS_PENDING);

        when(reportRepository.findById(reportId)).thenReturn(Optional.of(report));

        assertThrows(RuntimeException.class, () -> reportService.giveRating(reportId, 5, "Ok"));
    }

    // --- 4. STATUS & OTHERS ---

    @Test
    void testUpdateStatus_Done() {
        UUID reportId = UUID.randomUUID();
        User reporter = new User();
        Report report = new Report();
        report.setReporter(reporter);
        report.setLocation("Loc");

        when(reportRepository.findById(reportId)).thenReturn(Optional.of(report));

        reportService.updateStatus(reportId, ConstUtil.STATUS_DONE);
        assertEquals(ConstUtil.STATUS_DONE, report.getStatus());
        verify(notificationRepository).save(any());
    }

    @Test
    void testUpdateStatus_Other() {
        UUID reportId = UUID.randomUUID();
        User reporter = new User();
        Report report = new Report();
        report.setReporter(reporter);
        report.setLocation("Loc");

        when(reportRepository.findById(reportId)).thenReturn(Optional.of(report));

        reportService.updateStatus(reportId, "ON_PROCESS");
        assertEquals("ON_PROCESS", report.getStatus());
        verify(notificationRepository).save(any());
    }

    @Test
    void testAssignStaff() {
        UUID reportId = UUID.randomUUID();
        UUID staffId = UUID.randomUUID();
        Report report = new Report();
        report.setReporter(new User());
        report.setLocation("Loc");
        User staff = new User(); staff.setName("Staff");

        when(reportRepository.findById(reportId)).thenReturn(Optional.of(report));
        when(userRepository.findById(staffId)).thenReturn(Optional.of(staff));

        reportService.assignStaff(reportId, staffId);
        
        assertEquals(staff, report.getAssignedStaff());
        assertEquals(ConstUtil.STATUS_IN_PROGRESS, report.getStatus());
    }

    @Test
    void testAssignStaff_Fail() {
        UUID reportId = UUID.randomUUID();
        UUID staffId = UUID.randomUUID();
        when(reportRepository.findById(reportId)).thenReturn(Optional.of(new Report()));
        when(userRepository.findById(staffId)).thenReturn(Optional.empty());

        assertThrows(RuntimeException.class, () -> reportService.assignStaff(reportId, staffId));
    }

    @Test
    void testRejectReport() {
        UUID reportId = UUID.randomUUID();
        Report report = new Report();
        report.setReporter(new User());
        when(reportRepository.findById(reportId)).thenReturn(Optional.of(report));

        reportService.rejectReport(reportId, "Bad");
        assertEquals("REJECTED", report.getStatus());
    }

    @Test
    void testGetStats() {
        assertNotNull(reportService.getDashboardStats());
    }

    @Test
    void testGetLists() {
        assertNotNull(reportService.getAllReports());
        assertNotNull(reportService.getMyReports(UUID.randomUUID()));
        assertNotNull(reportService.getMyTasks(UUID.randomUUID()));
    }
    
    @Test
    void testGetById_Fail() {
        UUID id = UUID.randomUUID();
        when(reportRepository.findById(id)).thenReturn(Optional.empty());
        assertThrows(RuntimeException.class, () -> reportService.getReportById(id));
    }
}