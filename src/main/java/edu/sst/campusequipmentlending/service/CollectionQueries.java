package edu.sst.campusequipmentlending.service;

import edu.sst.campusequipmentlending.dto.PageParameters;
import edu.sst.campusequipmentlending.exception.InvalidRequestException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;

import java.util.List;
import java.util.function.Function;

final class CollectionQueries {
    private CollectionQueries() {
    }

    static String normalizeTag(String tag) {
        if (tag == null || tag.isBlank() || tag.strip().length() > 40) {
            throw new InvalidRequestException("tag", "Tag must contain 1 to 40 characters after trimming");
        }
        return tag.strip();
    }

    static <T> Page<T> fetch(PageParameters params, Function<Pageable, Page<T>> query) {
        PageRequest page = PageRequest.of(params.getPage(), params.getSize(), Sort.by("id").ascending());
        if (page.getOffset() <= Integer.MAX_VALUE) {
            return query.apply(page);
        }

        // JPA accepts only int offsets. Obtain the filtered total without passing an overflowing offset.
        long total = query.apply(PageRequest.of(0, 1, page.getSort())).getTotalElements();
        return new PageImpl<>(List.of(), page, total);
    }
}
