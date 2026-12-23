package edu.sst.campusequipmentlending.dto;

import com.fasterxml.jackson.annotation.JsonSetter;
import com.fasterxml.jackson.annotation.Nulls;
import jakarta.validation.constraints.*;

import java.util.List;

public class LendingDeskProfilePatchRequest {
    @Pattern(regexp = "(?s).*\\P{javaWhitespace}.*")
    @Size(min = 2, max = 100)
    private String deskName;

    @Pattern(regexp = "(?s).*\\P{javaWhitespace}.*")
    @Size(max = 254)
    @Email
    private String email;

    @Pattern(regexp = "(?s).*\\P{javaWhitespace}.*")
    @Size(min = 5, max = 1000)
    private String equipmentSummary;

    @Size(max = 10)
    private List<@NotBlank @Size(max = 40) String> tags;

    public LendingDeskProfilePatchRequest() {
    }

    public String getDeskName() {
        return deskName;
    }

    @JsonSetter(nulls = Nulls.FAIL)
    public void setDeskName(String deskName) {
        this.deskName = deskName == null ? null : deskName.strip();
    }

    public String getEmail() {
        return email;
    }

    @JsonSetter(nulls = Nulls.FAIL)
    public void setEmail(String email) {
        this.email = email;
    }

    public String getEquipmentSummary() {
        return equipmentSummary;
    }

    @JsonSetter(nulls = Nulls.FAIL)
    public void setEquipmentSummary(String equipmentSummary) {
        this.equipmentSummary = equipmentSummary == null ? null : equipmentSummary.strip();
    }

    public List<String> getTags() {
        return tags;
    }

    @JsonSetter(nulls = Nulls.FAIL)
    public void setTags(List<String> tags) {
        this.tags = tags == null ? null : tags.stream()
                .map(tag -> tag == null ? null : tag.strip()).toList();
    }
}
