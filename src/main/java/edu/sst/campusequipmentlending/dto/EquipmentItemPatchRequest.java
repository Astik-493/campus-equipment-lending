package edu.sst.campusequipmentlending.dto;

import com.fasterxml.jackson.annotation.JsonSetter;
import com.fasterxml.jackson.annotation.Nulls;
import jakarta.validation.constraints.*;

import java.util.List;

public class EquipmentItemPatchRequest {
    @Pattern(regexp = "(?s).*\\P{javaWhitespace}.*")
    @Size(min = 2, max = 100)
    private String assetName;

    @Pattern(regexp = "(?s).*\\P{javaWhitespace}.*")
    @Size(min = 5, max = 1000)
    private String description;

    @Size(max = 10)
    private List<@NotBlank @Size(max = 40) String> tags;

    @Positive
    private Long ownerId;

    public EquipmentItemPatchRequest() {
    }

    public String getAssetName() {
        return assetName;
    }

    @JsonSetter(nulls = Nulls.FAIL)
    public void setAssetName(String assetName) {
        this.assetName = assetName == null ? null : assetName.strip();
    }

    public String getDescription() {
        return description;
    }

    @JsonSetter(nulls = Nulls.FAIL)
    public void setDescription(String description) {
        this.description = description == null ? null : description.strip();
    }

    public List<String> getTags() {
        return tags;
    }

    @JsonSetter(nulls = Nulls.FAIL)
    public void setTags(List<String> tags) {
        this.tags = tags == null ? null : tags.stream()
                .map(tag -> tag == null ? null : tag.strip()).toList();
    }

    public Long getOwnerId() {
        return ownerId;
    }

    @JsonSetter(nulls = Nulls.FAIL)
    public void setOwnerId(Long ownerId) {
        this.ownerId = ownerId;
    }
}
