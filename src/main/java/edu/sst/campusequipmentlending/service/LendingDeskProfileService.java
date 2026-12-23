package edu.sst.campusequipmentlending.service;

import edu.sst.campusequipmentlending.dto.*;
import edu.sst.campusequipmentlending.entity.LendingDeskProfile;
import edu.sst.campusequipmentlending.exception.DuplicateLendingDeskProfileEmailException;
import edu.sst.campusequipmentlending.exception.LendingDeskProfileNotFoundException;
import edu.sst.campusequipmentlending.repository.LendingDeskProfileRepository;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.sql.SQLException;
import java.util.Locale;
import java.util.Set;

@Service
@Transactional
public class LendingDeskProfileService {
    private final LendingDeskProfileRepository profiles;

    public LendingDeskProfileService(LendingDeskProfileRepository profiles) {
        this.profiles = profiles;
    }

    public LendingDeskProfileResponse create(LendingDeskProfileCreateRequest request) {
        LendingDeskProfile profile = new LendingDeskProfile();
        profile.setDeskName(request.getDeskName());
        setEmail(profile, request.getEmail());
        profile.setEquipmentSummary(request.getEquipmentSummary());
        profile.getTags().addAll(request.getTags());
        return saveProfile(profile);
    }

    public LendingDeskProfileResponse replace(Long id, LendingDeskProfileReplaceRequest request) {
        LendingDeskProfile profile = requireProfile(id);
        profile.setDeskName(request.getDeskName());
        setEmail(profile, request.getEmail());
        profile.setEquipmentSummary(request.getEquipmentSummary());
        profile.getTags().clear();
        profile.getTags().addAll(request.getTags());
        return saveProfile(profile);
    }

    public LendingDeskProfileResponse patch(Long id, LendingDeskProfilePatchRequest request) {
        LendingDeskProfile profile = requireProfile(id);
        if (request.getDeskName() != null) {
            profile.setDeskName(request.getDeskName());
        }
        if (request.getEmail() != null) {
            setEmail(profile, request.getEmail());
        }
        if (request.getEquipmentSummary() != null) {
            profile.setEquipmentSummary(request.getEquipmentSummary());
        }
        if (request.getTags() != null) {
            profile.getTags().clear();
            profile.getTags().addAll(request.getTags());
        }
        return saveProfile(profile);
    }

    public LendingDeskProfilePageResponse findAll(PageParameters paging) {
        var result = CollectionQueries.fetch(paging, profiles::findAll);
        return new LendingDeskProfilePageResponse(result.map(this::toResponse));
    }

    public LendingDeskProfileResponse findById(Long id) {
        return toResponse(requireProfile(id));
    }

    public LendingDeskProfilePageResponse searchByTag(String tag, PageParameters paging) {
        String term = CollectionQueries.normalizeTag(tag);
        var result = CollectionQueries.fetch(paging, page -> profiles.findDistinctByTag(term, page));
        return new LendingDeskProfilePageResponse(result.map(this::toResponse));
    }

    private void setEmail(LendingDeskProfile profile, String email) {
        String normalized = email.toLowerCase(Locale.ROOT);
        if (profiles.findByEmailIgnoreCase(normalized)
                .filter(existing -> !existing.getId().equals(profile.getId())).isPresent()) {
            throw new DuplicateLendingDeskProfileEmailException();
        }
        profile.setEmail(normalized);
    }

    private LendingDeskProfileResponse saveProfile(LendingDeskProfile profile) {
        try {
            // Flush here so a concurrent duplicate is caught before the transaction ends.
            return toResponse(profiles.saveAndFlush(profile));
        } catch (DataIntegrityViolationException ex) {
            // MySQL error 1062 identifies a duplicate key. Other failures must stay visible.
            if (ex.getMostSpecificCause() instanceof SQLException sql && sql.getErrorCode() == 1062) {
                throw new DuplicateLendingDeskProfileEmailException();
            }
            throw ex;
        }
    }

    private LendingDeskProfile requireProfile(Long id) {
        return profiles.findById(id)
                .orElseThrow(() -> new LendingDeskProfileNotFoundException(id));
    }

    private LendingDeskProfileResponse toResponse(LendingDeskProfile profile) {
        return new LendingDeskProfileResponse(profile.getId(), profile.getDeskName(),
                profile.getEmail(), profile.getEquipmentSummary(), Set.copyOf(profile.getTags()));
    }
}
