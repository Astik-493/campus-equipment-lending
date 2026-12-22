package edu.sst.campusequipmentlending.dto;

import java.util.Set;

public class EquipmentItemResponse {
    private final Long id;

    private final String assetName;

    private final String description;

    private final Set<String> tags;

    private final Long ownerId;

    public EquipmentItemResponse(Long id, String assetName, String description, Set<String> tags, Long ownerId) {
        this.id = id;
        this.assetName = assetName;
        this.description = description;
        this.tags = tags;
        this.ownerId = ownerId;
    }

    public Long getId() {
        return id;
    }

    public String getAssetName() {
        return assetName;
    }

    public String getDescription() {
        return description;
    }

    public Set<String> getTags() {
        return tags;
    }

    public Long getOwnerId() {
        return ownerId;
    }
}
