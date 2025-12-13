package org.delcom.app.dto;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class ReportStatsDTOTest {
    @Test
    void testDto() {
        ReportStatsDTO dto = new ReportStatsDTO(10, 2, 3, 5);
        assertEquals(10, dto.getTotalReports());
        assertEquals(2, dto.getPendingCount());
        assertEquals(3, dto.getInProgressCount());
        assertEquals(5, dto.getCompletedCount());
    }
}