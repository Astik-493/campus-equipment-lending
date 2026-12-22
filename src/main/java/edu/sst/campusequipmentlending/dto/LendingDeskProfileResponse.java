package edu.sst.campusequipmentlending.dto;

import java.util.Set;

public class LendingDeskProfileResponse {
    private final Long id;

    private final String deskName;

    private final String email;

    private final String equipmentSummary;

    private final Set<String> tags;

    public LendingDeskProfileResponse(Long id, String deskName, String email, String equipmentSummary, Set<String> tags) {
        this.id = id;
        this.deskName = deskName;
        this.email = email;
        this.equipmentSummary = equipmentSummary;
        this.tags = tags;
    }

    public Long getId() {
        return id;
    }

    public String getDeskName() {
        return deskName;
    }

    public String getEmail() {
        return email;
    }

    public String getEquipmentSummary() {
        return equipmentSummary;
    }

    public Set<String> getTags() {
        return tags;
    }
}
