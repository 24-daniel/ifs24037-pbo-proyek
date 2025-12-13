package org.delcom.app.views;

import org.delcom.app.configs.AuthContext;
import org.delcom.app.configs.CustomAuthenticationSuccessHandler;
import org.delcom.app.entities.Report;
import org.delcom.app.entities.User;
import org.delcom.app.interceptors.AuthInterceptor;
import org.delcom.app.services.ReportService;
import org.delcom.app.services.UserService;
import org.delcom.app.utils.ConstUtil;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.web.servlet.MockMvc;

import java.security.Principal;
import java.util.Collections;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(StudentReportViewController.class)
@AutoConfigureMockMvc(addFilters = false)
class StudentReportViewControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private ReportService reportService;

    @MockBean
    private UserService userService;

    // Mock untuk Config Global (Wajib ada)
    @MockBean
    private CustomAuthenticationSuccessHandler successHandler;
    @MockBean
    private AuthInterceptor authInterceptor;
    @MockBean
    private AuthContext authContext;

    private User mockUser;
    private Principal mockPrincipal;

    @BeforeEach
    void setUp() {
        mockUser = new User();
        mockUser.setId(UUID.randomUUID());
        mockUser.setEmail("student@delcom.org");
        mockUser.setName("Student Test");
        mockUser.setRole(ConstUtil.ROLE_MAHASISWA);

        mockPrincipal = () -> "student@delcom.org";

        try {
            when(authInterceptor.preHandle(any(), any(), any())).thenReturn(true);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // ... TEST LAINNYA TETAP SAMA SEPERTI SEBELUMNYA ...

    // ========================================================================
    // BAGIAN EDIT FORM (YANG DIPERBAIKI AGAR HIJAU 100%)
    // ========================================================================

    @Test
    void testShowEditForm_Success_WithSplitLocation() throws Exception {
        // COVERAGE: fullLoc != null (TRUE) && contains (TRUE)
        when(userService.findByUsername(mockPrincipal.getName())).thenReturn(mockUser);
        
        Report report = new Report();
        report.setReporter(mockUser);
        report.setStatus(ConstUtil.STATUS_PENDING);
        report.setLocation("Gedung 5, Ruangan: 202"); 

        when(reportService.getReportById(any())).thenReturn(report);

        mockMvc.perform(get("/student/report/edit/" + UUID.randomUUID()).principal(mockPrincipal))
                .andExpect(status().isOk())
                .andExpect(model().attribute("reportForm", org.hamcrest.Matchers.hasProperty("location", org.hamcrest.Matchers.is("Gedung 5"))))
                .andExpect(model().attribute("reportForm", org.hamcrest.Matchers.hasProperty("roomName", org.hamcrest.Matchers.is("202"))));
    }

    @Test
    void testShowEditForm_Success_NoSplitLocation() throws Exception {
        // COVERAGE: fullLoc != null (TRUE) && contains (FALSE)
        when(userService.findByUsername(mockPrincipal.getName())).thenReturn(mockUser);
        
        Report report = new Report();
        report.setReporter(mockUser);
        report.setStatus(ConstUtil.STATUS_PENDING);
        report.setLocation("Taman Tengah");

        when(reportService.getReportById(any())).thenReturn(report);

        mockMvc.perform(get("/student/report/edit/" + UUID.randomUUID()).principal(mockPrincipal))
                .andExpect(status().isOk())
                .andExpect(model().attribute("reportForm", org.hamcrest.Matchers.hasProperty("location", org.hamcrest.Matchers.is("Taman Tengah"))));
    }

    @Test
    void testShowEditForm_LocationNull() throws Exception {
        // COVERAGE BARU: fullLoc == null (FALSE)
        // Ini akan menghijaukan bagian "fullLoc != null" yang masih kuning
        when(userService.findByUsername(mockPrincipal.getName())).thenReturn(mockUser);
        
        Report report = new Report();
        report.setReporter(mockUser);
        report.setStatus(ConstUtil.STATUS_PENDING);
        report.setLocation(null); // <--- LOKASI NULL

        when(reportService.getReportById(any())).thenReturn(report);

        mockMvc.perform(get("/student/report/edit/" + UUID.randomUUID()).principal(mockPrincipal))
                .andExpect(status().isOk())
                .andExpect(view().name("pages/report/edit"))
                // Memastikan tidak error dan field location kosong
                .andExpect(model().attribute("reportForm", org.hamcrest.Matchers.hasProperty("location", org.hamcrest.Matchers.nullValue())));
    }

    // ========================================================================
    // SISA TEST LAINNYA (TETAPKAN SAMA AGAR COVERAGE LAIN TIDAK TURUN)
    // ========================================================================

    @Test
    void testMyReports_PrincipalNull_ShouldRedirectLogin() throws Exception {
        mockMvc.perform(get("/student/reports")) 
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/auth/login"));
    }

    @Test
    void testMyReports_UserNull_ShouldRedirectLogin() throws Exception {
        when(userService.findByUsername(mockPrincipal.getName())).thenReturn(null);
        mockMvc.perform(get("/student/reports").principal(mockPrincipal))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/auth/login"));
    }

    @Test
    void testMyReports_Success() throws Exception {
        when(userService.findByUsername(mockPrincipal.getName())).thenReturn(mockUser);
        when(reportService.getMyReports(mockUser.getId())).thenReturn(Collections.emptyList());
        mockMvc.perform(get("/student/reports").principal(mockPrincipal))
                .andExpect(status().isOk())
                .andExpect(view().name(ConstUtil.TEMPLATE_REPORT_LIST));
    }

    @Test
    void testShowForm() throws Exception {
        mockMvc.perform(get("/student/report/new"))
                .andExpect(status().isOk())
                .andExpect(view().name(ConstUtil.TEMPLATE_REPORT_FORM));
    }

    @Test
    void testSaveReport_UserNull() throws Exception {
        when(userService.findByUsername(mockPrincipal.getName())).thenReturn(null);
        mockMvc.perform(post("/student/report/save").principal(mockPrincipal))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/auth/login"));
    }

    @Test
    void testSaveReport_PhotoEmpty_ShouldFail() throws Exception {
        when(userService.findByUsername(mockPrincipal.getName())).thenReturn(mockUser);
        MockMultipartFile emptyFile = new MockMultipartFile("evidencePhoto", "", "image/jpeg", new byte[0]);
        mockMvc.perform(multipart("/student/report/save").file(emptyFile).principal(mockPrincipal))
                .andExpect(status().isOk())
                .andExpect(model().attributeHasFieldErrors("reportForm", "evidencePhoto"));
    }

    @Test
    void testSaveReport_BindingErrors() throws Exception {
        when(userService.findByUsername(mockPrincipal.getName())).thenReturn(mockUser);
        MockMultipartFile file = new MockMultipartFile("evidencePhoto", "f.jpg", "image/jpeg", "A".getBytes());
        mockMvc.perform(multipart("/student/report/save").file(file).param("location", "").principal(mockPrincipal))
                .andExpect(status().isOk());
    }

    @Test
    void testSaveReport_Success() throws Exception {
        when(userService.findByUsername(mockPrincipal.getName())).thenReturn(mockUser);
        MockMultipartFile file = new MockMultipartFile("evidencePhoto", "f.jpg", "image/jpeg", "A".getBytes());
        mockMvc.perform(multipart("/student/report/save").file(file).param("location", "G").param("roomName", "1").param("description", "D").principal(mockPrincipal))
                .andExpect(status().is3xxRedirection())
                .andExpect(flash().attributeExists("success"));
    }

    @Test
    void testSaveReport_Exception() throws Exception {
        when(userService.findByUsername(mockPrincipal.getName())).thenReturn(mockUser);
        MockMultipartFile file = new MockMultipartFile("evidencePhoto", "f.jpg", "image/jpeg", "A".getBytes());
        doThrow(new RuntimeException("Error")).when(reportService).createReport(any(), any());
        mockMvc.perform(multipart("/student/report/save").file(file).param("location", "G").param("roomName", "1").param("description", "D").principal(mockPrincipal))
                .andExpect(status().is3xxRedirection())
                .andExpect(flash().attributeExists("error"));
    }

    @Test
    void testShowEditForm_UserNull() throws Exception {
        when(userService.findByUsername(mockPrincipal.getName())).thenReturn(null);
        mockMvc.perform(get("/student/report/edit/" + UUID.randomUUID()).principal(mockPrincipal))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/auth/login"));
    }

    @Test
    void testShowEditForm_NotOwner() throws Exception {
        when(userService.findByUsername(mockPrincipal.getName())).thenReturn(mockUser);
        User other = new User(); other.setId(UUID.randomUUID());
        Report r = new Report(); r.setReporter(other); r.setStatus(ConstUtil.STATUS_PENDING);
        when(reportService.getReportById(any())).thenReturn(r);
        mockMvc.perform(get("/student/report/edit/" + UUID.randomUUID()).principal(mockPrincipal))
                .andExpect(status().is3xxRedirection());
    }

    @Test
    void testShowEditForm_NotPending() throws Exception {
        when(userService.findByUsername(mockPrincipal.getName())).thenReturn(mockUser);
        Report r = new Report(); r.setReporter(mockUser); r.setStatus(ConstUtil.STATUS_DONE);
        when(reportService.getReportById(any())).thenReturn(r);
        mockMvc.perform(get("/student/report/edit/" + UUID.randomUUID()).principal(mockPrincipal))
                .andExpect(status().is3xxRedirection());
    }

    @Test
    void testShowEditForm_Exception() throws Exception {
        when(userService.findByUsername(mockPrincipal.getName())).thenReturn(mockUser);
        when(reportService.getReportById(any())).thenThrow(new RuntimeException("Error"));
        mockMvc.perform(get("/student/report/edit/" + UUID.randomUUID()).principal(mockPrincipal))
                .andExpect(status().is3xxRedirection())
                .andExpect(flash().attributeExists("error"));
    }

    @Test
    void testUpdateReport_UserNull() throws Exception {
        when(userService.findByUsername(mockPrincipal.getName())).thenReturn(null);
        mockMvc.perform(post("/student/report/update").param("reportId", UUID.randomUUID().toString()).principal(mockPrincipal))
                .andExpect(status().is3xxRedirection());
    }

    @Test
    void testUpdateReport_ValidationErrors() throws Exception {
        when(userService.findByUsername(mockPrincipal.getName())).thenReturn(mockUser);
        mockMvc.perform(post("/student/report/update").param("reportId", UUID.randomUUID().toString()).param("description", "").principal(mockPrincipal))
                .andExpect(status().isOk());
    }

    @Test
    void testUpdateReport_Success() throws Exception {
        when(userService.findByUsername(mockPrincipal.getName())).thenReturn(mockUser);
        mockMvc.perform(post("/student/report/update").param("reportId", UUID.randomUUID().toString()).param("description", "D").param("location", "L").param("roomName", "R").principal(mockPrincipal))
                .andExpect(status().is3xxRedirection())
                .andExpect(flash().attributeExists("success"));
    }

    @Test
    void testUpdateReport_Exception() throws Exception {
        when(userService.findByUsername(mockPrincipal.getName())).thenReturn(mockUser);
        doThrow(new RuntimeException("Error")).when(reportService).editReport(any(), any(), any());
        mockMvc.perform(post("/student/report/update").param("reportId", UUID.randomUUID().toString()).param("description", "D").param("location", "L").param("roomName", "R").principal(mockPrincipal))
                .andExpect(status().is3xxRedirection())
                .andExpect(flash().attributeExists("error"));
    }

    @Test
    void testSaveRating_Success() throws Exception {
        mockMvc.perform(post("/student/report/rate").param("reportId", UUID.randomUUID().toString()).param("rating", "5").param("feedback", "Ok"))
                .andExpect(status().is3xxRedirection())
                .andExpect(flash().attributeExists("success"));
    }

    @Test
    void testSaveRating_Exception() throws Exception {
        doThrow(new RuntimeException("Error")).when(reportService).giveRating(any(), any(), any());
        mockMvc.perform(post("/student/report/rate").param("reportId", UUID.randomUUID().toString()).param("rating", "5").param("feedback", "Ok"))
                .andExpect(status().is3xxRedirection())
                .andExpect(flash().attributeExists("error"));
    }
}