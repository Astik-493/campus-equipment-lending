package edu.sst.campusequipmentlending.dto;

import jakarta.validation.constraints.*;

import java.util.List;

public class EquipmentItemReplaceRequest {
    @NotBlank
    @Size(min = 2, max = 100)
    private String assetName;

    @NotBlank
    @Size(min = 5, max = 1000)
    private String description;

    @NotNull
    @Size(max = 10)
    private List<@NotBlank @Size(max = 40) String> tags;

    @NotNull
    @Positive
    private Long ownerId;

    public EquipmentItemReplaceRequest() {
    }

    public String getAssetName() {
        return assetName;
    }

    public void setAssetName(String assetName) {
        this.assetName = assetName == null ? null : assetName.strip();
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description == null ? null : description.strip();
    }

    public List<String> getTags() {
        return tags;
    }

    public void setTags(List<String> tags) {
        this.tags = tags == null ? null : tags.stream()
                .map(tag -> tag == null ? null : tag.strip()).toList();
    }

    public Long getOwnerId() {
        return ownerId;
    }

    public void setOwnerId(Long ownerId) {
        this.ownerId = ownerId;
    }
}
