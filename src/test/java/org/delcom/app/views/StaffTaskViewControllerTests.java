package org.delcom.app.views;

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

import java.security.Principal;
import java.util.Collections;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@ExtendWith(MockitoExtension.class)
class StaffTaskViewControllerTest {

    private MockMvc mockMvc;

    @Mock
    private ReportService reportService;

    @Mock
    private UserService userService;

    @InjectMocks
    private StaffTaskViewController controller;

    private User mockUser;
    private Principal mockPrincipal;

    @BeforeEach
    void setup() {
        mockMvc = MockMvcBuilders.standaloneSetup(controller).build();

        mockUser = new User();
        mockUser.setId(UUID.randomUUID());
        mockUser.setEmail("staff@test.com");

        mockPrincipal = mock(Principal.class);
    }

    // ==========================================
    // 1. TEST HALAMAN TASKS (myTasks)
    // ==========================================

    @Test
    void testMyTasks_Success() throws Exception {
        // Skenario: Login sebagai Staff
        when(mockPrincipal.getName()).thenReturn("staff@test.com");
        when(userService.findByUsername("staff@test.com")).thenReturn(mockUser);
        when(reportService.getMyTasks(mockUser.getId())).thenReturn(Collections.emptyList());

        mockMvc.perform(get("/staff/tasks").principal(mockPrincipal))
                .andExpect(status().isOk())
                .andExpect(view().name(ConstUtil.TEMPLATE_STAFF_TASKS))
                .andExpect(model().attributeExists("tasks"))
                .andExpect(model().attributeExists("user"));
    }

    @Test
    void testMyTasks_NotLoggedIn() throws Exception {
        // Skenario: Belum Login (Principal null)
        // Menghijaukan baris: if (principal == null) return "redirect:/auth/login";
        mockMvc.perform(get("/staff/tasks"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/auth/login"));
    }

    // ==========================================
    // 2. TEST COMPLETE TASK (completeTask)
    // ==========================================

    @Test
    void testCompleteTask() throws Exception {
        // Skenario: Staff menekan tombol "Selesai"
        // Menghijaukan method POST completeTask
        UUID reportId = UUID.randomUUID();
        
        // Simulasi Service Sukses
        doNothing().when(reportService).updateStatus(reportId, ConstUtil.STATUS_DONE);

        mockMvc.perform(post("/staff/report/complete")
                        .param("reportId", reportId.toString()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/staff/tasks"));
        
        // Pastikan service dipanggil dengan benar
        verify(reportService).updateStatus(reportId, ConstUtil.STATUS_DONE);
    }
}