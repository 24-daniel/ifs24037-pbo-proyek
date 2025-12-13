package org.delcom.app.dto;

import java.util.UUID;
import jakarta.validation.constraints.NotNull;

public class TaskAssignForm {

    @NotNull(message = "ID Laporan tidak boleh kosong")
    private UUID reportId;

    @NotNull(message = "Harus memilih petugas")
    private UUID staffId;

    public TaskAssignForm() {}

    public UUID getReportId() { return reportId; }
    public void setReportId(UUID reportId) { this.reportId = reportId; }

    public UUID getStaffId() { return staffId; }
    public void setStaffId(UUID staffId) { this.staffId = staffId; }
}