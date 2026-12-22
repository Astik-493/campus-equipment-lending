package edu.sst.campusequipmentlending.dto;

import jakarta.validation.constraints.*;

import java.util.Set;

public class EquipmentItemPatchRequest {
    @Pattern(regexp = "(?s).*\\P{javaWhitespace}.*")
    @Size(max = 255)
    private String assetName;

    @Pattern(regexp = "(?s).*\\P{javaWhitespace}.*")
    @Size(max = 255)
    private String description;

    private Set<@NotBlank @Size(max = 255) String> tags;

    @Positive
    private Long ownerId;

    public EquipmentItemPatchRequest() {
    }

    public String getAssetName() {
        return assetName;
    }

    public void setAssetName(String assetName) {
        this.assetName = assetName;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public Set<String> getTags() {
        return tags;
    }

    public void setTags(Set<String> tags) {
        this.tags = tags;
    }

    public Long getOwnerId() {
        return ownerId;
    }

    public void setOwnerId(Long ownerId) {
        this.ownerId = ownerId;
    }
}
