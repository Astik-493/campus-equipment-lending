package edu.sst.campusequipmentlending.dto;

import jakarta.validation.constraints.*;

import java.util.List;

public class LendingDeskProfileReplaceRequest {
    @NotBlank
    @Size(min = 2, max = 100)
    private String deskName;

    @NotBlank
    @Size(max = 254)
    @Email
    private String email;

    @NotBlank
    @Size(min = 5, max = 1000)
    private String equipmentSummary;

    @NotNull
    @Size(max = 10)
    private List<@NotBlank @Size(max = 40) String> tags;

    public LendingDeskProfileReplaceRequest() {
    }

    public String getDeskName() {
        return deskName;
    }

    public void setDeskName(String deskName) {
        this.deskName = deskName == null ? null : deskName.strip();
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
        this.equipmentSummary = equipmentSummary == null ? null : equipmentSummary.strip();
    }

    public List<String> getTags() {
        return tags;
    }

    public void setTags(List<String> tags) {
        this.tags = tags == null ? null : tags.stream()
                .map(tag -> tag == null ? null : tag.strip()).toList();
    }
}
