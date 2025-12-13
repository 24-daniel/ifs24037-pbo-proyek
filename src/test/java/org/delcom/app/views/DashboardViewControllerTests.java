package org.delcom.app.views;

import org.delcom.app.dto.ReportStatsDTO;
import org.delcom.app.entities.User;
import org.delcom.app.services.ReportService;
import org.delcom.app.services.UserService;
import org.delcom.app.utils.ConstUtil;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.util.Collections;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@ExtendWith(MockitoExtension.class)
class DashboardViewControllerTest {

    private MockMvc mockMvc;

    @Mock
    private ReportService reportService;

    @Mock
    private UserService userService;

    @InjectMocks
    private DashboardViewController controller;

    @BeforeEach
    void setup() {
        // Setup Standalone MockMVC
        mockMvc = MockMvcBuilders.standaloneSetup(controller).build();
    }

    // ==========================================
    // 1. TEST HALAMAN DASHBOARD (GET)
    // ==========================================

    @Test
    void testDashboardPage() throws Exception {
        // PERBAIKAN: Kita harus siapkan data Dummy untuk semua Service yang dipanggil controller
        
        // 1. Mock Report Service (Stats)
        when(reportService.getDashboardStats()).thenReturn(new ReportStatsDTO(10, 5, 2, 3));
        
        // 2. Mock Report Service (List Laporan)
        when(reportService.getAllReports()).thenReturn(Collections.emptyList());
        
        // 3. Mock User Service (List Staff)
        when(userService.getAllStaff()).thenReturn(Collections.emptyList());

        // Jalankan Test
        // Perhatikan: Karena Controller Anda meminta @AuthenticationPrincipal User user,
        // MockMvc Standalone agak sulit mensimulasikan itu tanpa SecurityContext.
        // TAPI, karena di dalam method controller 'user' tidak dipakai untuk logic vital (hanya pass-through),
        // biasanya test ini tetap jalan meskipun user null, ASALKAN service-nya sudah di-mock seperti di atas.
        
        mockMvc.perform(get("/admin/dashboard"))
                .andExpect(status().isOk())
                .andExpect(view().name(ConstUtil.TEMPLATE_DASHBOARD))
                .andExpect(model().attributeExists("stats"))     // Pastikan stats ada
                .andExpect(model().attributeExists("reports"))   // Pastikan reports ada
                .andExpect(model().attributeExists("staffList")) // Pastikan staffList ada
                .andExpect(model().attributeExists("assignForm")); // Pastikan form ada
    }

    // ==========================================
    // 2. TEST ASSIGN TASK (POST)
    // ==========================================

    @Test
    void testAssignTask_Success() throws Exception {
        doNothing().when(reportService).assignStaff(any(), any());

        mockMvc.perform(post("/admin/assign")
                        .param("reportId", UUID.randomUUID().toString())
                        .param("staffId", UUID.randomUUID().toString()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/admin/dashboard"))
                .andExpect(flash().attributeExists("success"));
    }

    @Test
    void testAssignTask_Exception() throws Exception {
        doThrow(new RuntimeException("Staff sibuk")).when(reportService).assignStaff(any(), any());

        mockMvc.perform(post("/admin/assign")
                        .param("reportId", UUID.randomUUID().toString())
                        .param("staffId", UUID.randomUUID().toString()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/admin/dashboard"))
                .andExpect(flash().attributeExists("error"));
    }
}