
package com.campuscare.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

public class AssignGrievanceRequest {

    @NotBlank(message = "Officer email is required")
    @Email(message = "Enter a valid officer email")
    private String officerEmail;

    public AssignGrievanceRequest() {}

    public String getOfficerEmail() {
        return officerEmail;
    }

    public void setOfficerEmail(String officerEmail) {
        this.officerEmail = officerEmail;
    }
}
