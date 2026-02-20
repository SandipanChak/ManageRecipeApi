package com.github.sandipan.common.filter;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * Search Request used for filtering
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class QueryRequest implements Serializable {

    private static final long serialVersionUID = 8514625832019794838L;

    private List<SearchFilterRequest> filters;

    private List<SortingParameterRequest> sorts;

    private Integer page;

    private Integer size;

    public List<SearchFilterRequest> getFilters() {
        if (Objects.isNull(this.filters)) return new ArrayList<>();
        return this.filters;
    }

    public List<SortingParameterRequest> getSorts() {
        if (Objects.isNull(this.sorts)) return new ArrayList<>();
        return this.sorts;
    }
}
