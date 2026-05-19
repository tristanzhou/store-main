package com.example.store.dto;

import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;

@Data
@NoArgsConstructor
public class QueryRequest {

    private int page = 0;
    private int size = 20;
    private String sortBy = "id";
    private String sortDir = "ASC";

    public Pageable toPageable() {
        Sort.Direction direction = Sort.Direction.fromString(sortDir);
        return PageRequest.of(page, size, Sort.by(direction, sortBy));
    }

}
