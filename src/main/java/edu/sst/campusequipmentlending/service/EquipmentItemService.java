package edu.sst.campusequipmentlending.service;

import edu.sst.campusequipmentlending.dto.*;
import edu.sst.campusequipmentlending.entity.EquipmentItem;
import edu.sst.campusequipmentlending.entity.LendingDeskProfile;
import edu.sst.campusequipmentlending.exception.EquipmentItemNotFoundException;
import edu.sst.campusequipmentlending.exception.LendingDeskProfileNotFoundException;
import edu.sst.campusequipmentlending.repository.EquipmentItemRepository;
import edu.sst.campusequipmentlending.repository.LendingDeskProfileRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Set;

@Service
@Transactional
public class EquipmentItemService {
    private final EquipmentItemRepository items;
    private final LendingDeskProfileRepository profiles;

    public EquipmentItemService(EquipmentItemRepository items, LendingDeskProfileRepository profiles) {
        this.items = items;
        this.profiles = profiles;
    }

    public EquipmentItemResponse create(EquipmentItemCreateRequest request) {
        EquipmentItem item = new EquipmentItem();
        item.setAssetName(request.getAssetName());
        item.setDescription(request.getDescription());
        item.getTags().addAll(request.getTags());
        item.setOwner(requireProfile(request.getOwnerId()));
        return toResponse(items.save(item));
    }

    public EquipmentItemResponse replace(Long id, EquipmentItemReplaceRequest request) {
        EquipmentItem item = requireItem(id);
        item.setAssetName(request.getAssetName());
        item.setDescription(request.getDescription());
        item.getTags().clear();
        item.getTags().addAll(request.getTags());
        item.setOwner(requireProfile(request.getOwnerId()));
        return toResponse(items.save(item));
    }

    public EquipmentItemResponse patch(Long id, EquipmentItemPatchRequest request) {
        EquipmentItem item = requireItem(id);
        if (request.getAssetName() != null) {
            item.setAssetName(request.getAssetName());
        }
        if (request.getDescription() != null) {
            item.setDescription(request.getDescription());
        }
        if (request.getTags() != null) {
            item.getTags().clear();
            item.getTags().addAll(request.getTags());
        }
        if (request.getOwnerId() != null) {
            item.setOwner(requireProfile(request.getOwnerId()));
        }
        return toResponse(items.save(item));
    }

    public EquipmentItemPageResponse findAll(PageParameters paging) {
        var result = CollectionQueries.fetch(paging, items::findAll);
        return new EquipmentItemPageResponse(result.map(this::toResponse));
    }

    public EquipmentItemResponse findById(Long id) {
        return toResponse(requireItem(id));
    }

    public EquipmentItemPageResponse searchByTag(String tag, PageParameters paging) {
        String term = CollectionQueries.normalizeTag(tag);
        var result = CollectionQueries.fetch(paging, page -> items.findDistinctByTag(term, page));
        return new EquipmentItemPageResponse(result.map(this::toResponse));
    }

    public EquipmentItemPageResponse findByOwnerId(Long ownerId, PageParameters paging) {
        requireProfile(ownerId);
        var result = CollectionQueries.fetch(paging, page -> items.findByOwner_Id(ownerId, page));
        return new EquipmentItemPageResponse(result.map(this::toResponse));
    }

    private EquipmentItem requireItem(Long id) {
        return items.findById(id)
                .orElseThrow(() -> new EquipmentItemNotFoundException(id));
    }

    private LendingDeskProfile requireProfile(Long id) {
        return profiles.findById(id)
                .orElseThrow(() -> new LendingDeskProfileNotFoundException(id));
    }

    private EquipmentItemResponse toResponse(EquipmentItem item) {
        return new EquipmentItemResponse(item.getId(), item.getAssetName(),
                item.getDescription(), Set.copyOf(item.getTags()), item.getOwner().getId());
    }
}
