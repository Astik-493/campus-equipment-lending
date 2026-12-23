package edu.sst.campusequipmentlending.controller;

import edu.sst.campusequipmentlending.dto.*;
import edu.sst.campusequipmentlending.service.EquipmentItemService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/listings")
public class EquipmentItemController {
    private final EquipmentItemService service;

    public EquipmentItemController(EquipmentItemService service) {
        this.service = service;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public EquipmentItemResponse create(@Valid @RequestBody EquipmentItemCreateRequest request) {
        return service.create(request);
    }

    @GetMapping
    public EquipmentItemPageResponse findAll(@Valid @ModelAttribute PageParameters paging) {
        return service.findAll(paging);
    }

    @GetMapping("/{id}")
    public EquipmentItemResponse findById(@PathVariable @Positive Long id) {
        return service.findById(id);
    }

    @PutMapping("/{id}")
    public EquipmentItemResponse replace(@PathVariable @Positive Long id,
            @Valid @RequestBody EquipmentItemReplaceRequest request) {
        return service.replace(id, request);
    }

    @PatchMapping("/{id}")
    public EquipmentItemResponse patch(@PathVariable @Positive Long id,
            @Valid @RequestBody EquipmentItemPatchRequest request) {
        return service.patch(id, request);
    }

    @GetMapping("/search")
    public EquipmentItemPageResponse searchByTag(@RequestParam @NotBlank String tag,
            @Valid @ModelAttribute PageParameters paging) {
        return service.searchByTag(tag, paging);
    }

    @GetMapping("/by-owner/{ownerId}")
    public EquipmentItemPageResponse findByOwnerId(@PathVariable @Positive Long ownerId,
            @Valid @ModelAttribute PageParameters paging) {
        return service.findByOwnerId(ownerId, paging);
    }
}
