package com.github.sandipan.common.filter;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.util.List;

/**
 * Filter Request used for filtering
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SearchFilterRequest implements Serializable {

    private static final long serialVersionUID = 6293344849078612450L;

    private String key;

    private OperationPredicate OperationPredicate;

    private SearchType SearchType;

    private transient Object value;

    private transient Object valueTo;

    private transient List<Object> values;
}
