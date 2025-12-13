package org.delcom.app.dto;

import org.springframework.web.multipart.MultipartFile;
import jakarta.validation.constraints.NotBlank;

public class ReportForm {

    // 1. LOKASI UMUM (Dari Dropdown)
    @NotBlank(message = "Silakan pilih lokasi gedung/lantai")
    private String location;

    // 2. DETAIL RUANGAN (Input Manual Baru)
    // Sesuai skenario: User mengetik nomor ruangan atau jenis toilet di sini
    @NotBlank(message = "Detail ruangan harus diisi (Nomor ruangan / Jenis Toilet)")
    private String roomName;

    @NotBlank(message = "Deskripsi keluhan harus diisi")
    private String description;

    // Foto bukti (Validasi manual di Controller untuk Create, Optional untuk Edit)
    private MultipartFile evidencePhoto;

    // Penanda hapus foto (Checkbox di Edit)
    private boolean removePhoto;

    public ReportForm() {}

    // ======= Getters Setters =======
    
    public String getLocation() { return location; }
    public void setLocation(String location) { this.location = location; }

    // Getter & Setter untuk RoomName (PENTING)
    public String getRoomName() { return roomName; }
    public void setRoomName(String roomName) { this.roomName = roomName; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public MultipartFile getEvidencePhoto() { return evidencePhoto; }
    public void setEvidencePhoto(MultipartFile evidencePhoto) { this.evidencePhoto = evidencePhoto; }

    public boolean isRemovePhoto() { return removePhoto; }
    public void setRemovePhoto(boolean removePhoto) { this.removePhoto = removePhoto; }

    // ======= VALIDASI HELPER =======
    
    public boolean isPhotoEmpty() {
        return evidencePhoto == null || evidencePhoto.isEmpty();
    }

    public boolean isValidImage() {
        if (isPhotoEmpty()) return false;
        String contentType = evidencePhoto.getContentType();
        return contentType != null &&
                (contentType.equals("image/jpeg") ||
                 contentType.equals("image/png") ||
                 contentType.equals("image/jpg"));
    }

    public boolean isSizeValid(long maxSize) {
        return evidencePhoto != null && evidencePhoto.getSize() <= maxSize;
    }
}