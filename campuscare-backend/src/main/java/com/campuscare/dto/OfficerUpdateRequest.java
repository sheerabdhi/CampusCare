
package com.campuscare.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public class OfficerUpdateRequest {

    @NotBlank(message = "Status is required")
    private String status;

    @Size(max = 2000, message = "Response cannot exceed 2000 characters")
    private String officerResponse;

    @Size(max = 2000, message = "Notes cannot exceed 2000 characters")
    private String internalNotes;

    public OfficerUpdateRequest() {}

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getOfficerResponse() {
        return officerResponse;
    }

    public void setOfficerResponse(String officerResponse) {
        this.officerResponse = officerResponse;
    }

    public String getInternalNotes() {
        return internalNotes;
    }

    public void setInternalNotes(String internalNotes) {
        this.internalNotes = internalNotes;
    }
}
