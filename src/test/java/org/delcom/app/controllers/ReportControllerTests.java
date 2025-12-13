package org.delcom.app.controllers;

import org.delcom.app.configs.ApiResponse;
import org.delcom.app.configs.AuthContext;
import org.delcom.app.dto.ReportForm;
import org.delcom.app.dto.ReportStatsDTO;
import org.delcom.app.dto.TaskAssignForm;
import org.delcom.app.entities.Report;
import org.delcom.app.entities.User;
import org.delcom.app.services.ReportService;
import org.delcom.app.utils.ConstUtil;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.Collections;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ReportControllerTest {

    @Mock
    private ReportService reportService;

    @Mock
    private AuthContext authContext; // Mock yang akan disuntikkan

    private ReportController controller;
    private User mockUser;

    @BeforeEach
    void setup() {
        // 1. Inisialisasi Controller (Constructor asli hanya untuk service)
        controller = new ReportController(reportService);

        // 2. Suntikkan AuthContext ke field private menggunakan Reflection
        // Ini wajib karena di code asli Anda menggunakan @Autowired field
        ReflectionTestUtils.setField(controller, "authContext", authContext);

        // 3. Setup User Dummy yang umum
        mockUser = new User();
        mockUser.setId(UUID.randomUUID());
        mockUser.setName("Test User");
        mockUser.setRole(ConstUtil.ROLE_MAHASISWA);
    }

    // ========================================================================
    // 1. TEST CREATE REPORT
    // ========================================================================

    @Test
    void testCreateReport_Success() throws Exception {
        // Skenario: Login & Sukses
        when(authContext.isAuthenticated()).thenReturn(true);
        when(authContext.getAuthUser()).thenReturn(mockUser);
        when(reportService.createReport(any(), eq(mockUser.getId()))).thenReturn(new Report());

        ResponseEntity<ApiResponse<Report>> response = controller.createReport(new ReportForm());

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals("success", response.getBody().getStatus());
    }

    @Test
    void testCreateReport_NotAuthenticated() {
        // Skenario: Belum Login -> Error 401
        when(authContext.isAuthenticated()).thenReturn(false);

        ResponseEntity<ApiResponse<Report>> response = controller.createReport(new ReportForm());

        assertEquals(HttpStatus.UNAUTHORIZED, response.getStatusCode()); // 401
        assertEquals("fail", response.getBody().getStatus());
    }

    @Test
    void testCreateReport_Exception() throws Exception {
        // Skenario: Service Error -> Error 500 (Masuk blok Catch)
        when(authContext.isAuthenticated()).thenReturn(true);
        when(authContext.getAuthUser()).thenReturn(mockUser);
        
        doThrow(new RuntimeException("DB Error")).when(reportService).createReport(any(), any());

        ResponseEntity<ApiResponse<Report>> response = controller.createReport(new ReportForm());

        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode()); // 500
        assertEquals("error", response.getBody().getStatus());
    }

    // ========================================================================
    // 2. TEST GET ALL REPORTS (ADMIN)
    // ========================================================================

    @Test
    void testGetAllReports_Success_Admin() {
        // Skenario: User adalah ADMIN -> Boleh akses
        mockUser.setRole(ConstUtil.ROLE_ADMIN);
        when(authContext.getAuthUser()).thenReturn(mockUser);
        when(reportService.getAllReports()).thenReturn(Collections.emptyList());

        ResponseEntity<ApiResponse<List<Report>>> response = controller.getAllReports();

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody().getData());
    }

    @Test
    void testGetAllReports_Forbidden_NotAdmin() {
        // Skenario: User adalah MAHASISWA -> Ditolak 403
        mockUser.setRole(ConstUtil.ROLE_MAHASISWA);
        when(authContext.getAuthUser()).thenReturn(mockUser);

        ResponseEntity<ApiResponse<List<Report>>> response = controller.getAllReports();

        assertEquals(HttpStatus.FORBIDDEN, response.getStatusCode()); // 403
        assertEquals("fail", response.getBody().getStatus());
    }

    // ========================================================================
    // 3. TEST GET DASHBOARD STATS (ADMIN)
    // ========================================================================

    @Test
    void testGetStats() {
        // Cukup test sukses saja karena tidak ada logic if-else di dalamnya
        when(reportService.getDashboardStats()).thenReturn(new ReportStatsDTO(0,0,0,0));

        ResponseEntity<ApiResponse<ReportStatsDTO>> response = controller.getStats();

        assertEquals(HttpStatus.OK, response.getStatusCode());
    }

    // ========================================================================
    // 4. TEST ASSIGN STAFF (ADMIN)
    // ========================================================================

    @Test
    void testAssignStaff() {
        TaskAssignForm form = new TaskAssignForm();
        form.setReportId(UUID.randomUUID());
        form.setStaffId(UUID.randomUUID());

        ResponseEntity<ApiResponse<String>> response = controller.assignStaff(form);

        verify(reportService).assignStaff(form.getReportId(), form.getStaffId());
        assertEquals(HttpStatus.OK, response.getStatusCode());
    }

    // ========================================================================
    // 5. TEST GET MY REPORTS (MAHASISWA)
    // ========================================================================

    @Test
    void testGetMyReports() {
        when(authContext.getAuthUser()).thenReturn(mockUser);
        when(reportService.getMyReports(mockUser.getId())).thenReturn(Collections.emptyList());

        ResponseEntity<ApiResponse<List<Report>>> response = controller.getMyReports();

        assertEquals(HttpStatus.OK, response.getStatusCode());
    }

    // ========================================================================
    // 6. TEST GET MY TASKS (STAFF)
    // ========================================================================

    @Test
    void testGetMyTasks_Success_Staff() {
        // Skenario: User STAFF -> Boleh akses
        mockUser.setRole(ConstUtil.ROLE_STAFF);
        when(authContext.getAuthUser()).thenReturn(mockUser);
        when(reportService.getMyTasks(mockUser.getId())).thenReturn(Collections.emptyList());

        ResponseEntity<ApiResponse<List<Report>>> response = controller.getMyTasks();

        assertEquals(HttpStatus.OK, response.getStatusCode());
    }

    @Test
    void testGetMyTasks_Success_Admin() {
        // Skenario: User ADMIN -> Boleh akses juga (sesuai logika OR di code)
        mockUser.setRole(ConstUtil.ROLE_ADMIN);
        when(authContext.getAuthUser()).thenReturn(mockUser);
        when(reportService.getMyTasks(mockUser.getId())).thenReturn(Collections.emptyList());

        ResponseEntity<ApiResponse<List<Report>>> response = controller.getMyTasks();

        assertEquals(HttpStatus.OK, response.getStatusCode());
    }

    @Test
    void testGetMyTasks_Forbidden_Mahasiswa() {
        // Skenario: User MAHASISWA -> Ditolak 403
        // Ini menghijaukan baris if (!STAFF && !ADMIN)
        mockUser.setRole(ConstUtil.ROLE_MAHASISWA);
        when(authContext.getAuthUser()).thenReturn(mockUser);

        ResponseEntity<ApiResponse<List<Report>>> response = controller.getMyTasks();

        assertEquals(HttpStatus.FORBIDDEN, response.getStatusCode());
        assertEquals("fail", response.getBody().getStatus());
    }

    // ========================================================================
    // 7. TEST UPDATE STATUS
    // ========================================================================

    @Test
    void testUpdateStatus() {
        UUID id = UUID.randomUUID();
        String status = "DONE";

        ResponseEntity<ApiResponse<String>> response = controller.updateStatus(id, status);

        verify(reportService).updateStatus(id, status);
        assertEquals(HttpStatus.OK, response.getStatusCode());
    }
}