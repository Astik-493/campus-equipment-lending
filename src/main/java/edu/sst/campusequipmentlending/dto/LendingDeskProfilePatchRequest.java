package edu.sst.campusequipmentlending.dto;

import jakarta.validation.constraints.*;

import java.util.Set;

public class LendingDeskProfilePatchRequest {
    @Pattern(regexp = "(?s).*\\P{javaWhitespace}.*")
    @Size(max = 255)
    private String deskName;

    @Pattern(regexp = "(?s).*\\P{javaWhitespace}.*")
    @Size(max = 255)
    @Email
    private String email;

    @Pattern(regexp = "(?s).*\\P{javaWhitespace}.*")
    @Size(max = 255)
    private String equipmentSummary;

    private Set<@NotBlank @Size(max = 255) String> tags;

    public LendingDeskProfilePatchRequest() {
    }

    public String getDeskName() {
        return deskName;
    }

    public void setDeskName(String deskName) {
        this.deskName = deskName;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getEquipmentSummary() {
        return equipmentSummary;
    }

    public void setEquipmentSummary(String equipmentSummary) {
        this.equipmentSummary = equipmentSummary;
    }

    public Set<String> getTags() {
        return tags;
    }

    public void setTags(Set<String> tags) {
        this.tags = tags;
    }
}
