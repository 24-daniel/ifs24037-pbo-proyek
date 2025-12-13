package org.delcom.app.utils;

import java.util.Arrays;
import java.util.List;

public class ConstUtil {
    
    // Key untuk Session/Cookie
    public static final String KEY_AUTH_TOKEN = "AUTH_TOKEN";
    public static final String KEY_USER_ID = "USER_ID";
    public static final String KEY_USER_ROLE = "USER_ROLE";

    // ROLES
    public static final String ROLE_ADMIN = "ADMIN";
    public static final String ROLE_STAFF = "STAFF";
    public static final String ROLE_MAHASISWA = "MAHASISWA";

    // STATUS LAPORAN
    public static final String STATUS_PENDING = "PENDING";         
    public static final String STATUS_IN_PROGRESS = "IN_PROGRESS"; 
    public static final String STATUS_DONE = "DONE";               
    public static final String STATUS_REJECTED = "REJECTED"; // Tambahan agar aman di Service

    // TEMPLATES
    public static final String TEMPLATE_AUTH_LOGIN = "pages/auth/login";
    public static final String TEMPLATE_AUTH_REGISTER = "pages/auth/register";
    public static final String TEMPLATE_DASHBOARD = "pages/dashboard";
    public static final String TEMPLATE_REPORT_FORM = "pages/report/form";
    public static final String TEMPLATE_REPORT_LIST = "pages/report/list";
    public static final String TEMPLATE_STAFF_TASKS = "pages/staff/tasks";

    // ==============================================================
    // DAFTAR LOKASI FINAL (DROPDOWN MENU)
    // Skenario: Pilih ini dulu -> Lalu ketik detail ruangan manual
    // ==============================================================
    public static final List<String> CAMPUS_LOCATIONS = Arrays.asList(
        // --- GEDUNG 9 (3 Lantai) ---
        "Gedung 9 - Lantai 1",
        "Gedung 9 - Lantai 2",
        "Gedung 9 - Lantai 3",
        "Toilet Gedung 9",

        // --- GEDUNG 8 (2 Lantai) ---
        "Gedung 8 - Lantai 1",
        "Gedung 8 - Lantai 2",
        "Toilet Gedung 8",

        // --- GEDUNG 6 (2 Lantai) ---
        "Gedung 6 - Lantai 1",
        "Gedung 6 - Lantai 2",
        "Toilet Gedung 6",

        // --- GEDUNG 7 (2 Lantai) ---
        "Gedung 7 - Lantai 1",
        "Gedung 7 - Lantai 2",
        "Toilet Gedung 7",

        // --- GEDUNG 5 (2 Lantai, Toilet Kiri/Kanan) ---
        "Gedung 5 - Lantai 1",
        "Gedung 5 - Lantai 2",
        "Toilet Gedung 5 - Bagian Kiri",
        "Toilet Gedung 5 - Bagian Kanan",

        // --- GEDUNG 4 (2 Lantai) ---
        "Gedung 4 - Lantai 1 (Ruang Dosen)",
        "Gedung 4 - Lantai 2",
        "Toilet Gedung 4",

        // --- GEDUNG Rektorat (2 Lantai) ---
        "Gedung 1 - Lantai 1",
        "Gedung 1 - Lantai 2",
        "Toilet Gedung 1",

        // --- PERPUSTAKAAN ---
        "Perpustakaan - Lantai 1",
        "Perpustakaan - Lantai 2",
        "Toilet Perpustakaan",

        // --- FASILITAS LAIN ---
        "Auditorium",
        "Open Teater",
        "Koperasi",
        "Ruangan Tendik",
        "Ruangan SDI",
        "Dantop",
        "Parkiran Motor",
        "Parkiran Mobil",
        "Taman Tengah",
        "Gedung Serba Guna",
        "Parkiran Sepeda",
        "Saung"
    );
}
