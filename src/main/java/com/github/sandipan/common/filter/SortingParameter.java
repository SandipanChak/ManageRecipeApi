package com.github.sandipan.common.filter;

import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.Order;
import jakarta.persistence.criteria.Root;

/**
 * Sort directions used for filtering
 */
public enum SortingParameter {

    ASC {
        public <T> Order build(Root<T> root, CriteriaBuilder cb, SortingParameterRequest request) {
            return cb.asc(root.get(request.getKey()));
        }
    },
    DESC {
        public <T> Order build(Root<T> root, CriteriaBuilder cb, SortingParameterRequest request) {
            return cb.desc(root.get(request.getKey()));
        }
    };

    public abstract <T> Order build(Root<T> root, CriteriaBuilder cb, SortingParameterRequest request);
}
