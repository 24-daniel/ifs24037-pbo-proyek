package org.delcom.app.dto;

import org.junit.jupiter.api.Test;
import java.util.UUID;
import static org.junit.jupiter.api.Assertions.*;

class TaskAssignFormTest {
    @Test
    void testDto() {
        TaskAssignForm form = new TaskAssignForm();
        UUID id = UUID.randomUUID();
        form.setReportId(id);
        form.setStaffId(id);

        assertEquals(id, form.getReportId());
        assertEquals(id, form.getStaffId());
    }
}