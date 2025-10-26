package com.iprody.crm.inquiry_service.service.specification;

import com.iprody.crm.inquiry_service.model.inquiry.Inquiry;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.Predicate;
import jakarta.persistence.criteria.Root;
import org.springframework.data.jpa.domain.Specification;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class InquiryFilterSpecification implements Specification<Inquiry> {
    private final List<Condition> conditions = new ArrayList<>();
    private final List<Predicate> predicates = new ArrayList<>();

    public void addCondition(final Condition condition) {
        conditions.add(condition);
    }

    @Override
    public Predicate toPredicate(
            final Root<Inquiry> root, final CriteriaQuery<?> query, final CriteriaBuilder criteriaBuilder) {
        if (!conditions.isEmpty()) {
            buildPredicates(root, criteriaBuilder);
            return criteriaBuilder.and(predicates.toArray(new Predicate[0]));
        }
        return null;
    }

    private void buildPredicates(final Root root, final CriteriaBuilder criteriaBuilder) {
        conditions.forEach(condition -> predicates.add(getPredicate(condition, root, criteriaBuilder)));
    }

    private Predicate getPredicate(final Condition condition, final Root root, final CriteriaBuilder criteriaBuilder) {
        return switch (condition.getComparison()) {
            case STATUS -> buildContainsStatusPredicate(root, criteriaBuilder, condition);
            case PRODUCT -> buildContainsProductPredicate(root, criteriaBuilder, condition);
            case MANAGER -> buildContainsManagerPredicate(root, criteriaBuilder, condition);
            case CUSTOMER -> buildContainsCustomerPredicate(root, criteriaBuilder, condition);
        };
    }

    private Predicate buildContainsStatusPredicate(
            final Root root, final CriteriaBuilder criteriaBuilder, final Condition condition) {
        return criteriaBuilder.like(root.get("status"), "%" + condition.getValue() + "%");
    }

    private Predicate buildContainsCustomerPredicate(
            final Root root, final CriteriaBuilder criteriaBuilder, final Condition condition) {
        return criteriaBuilder
                .equal(root.get("customer").get("id"), condition.getValue());
    }

    private Predicate buildContainsManagerPredicate(
            final Root root, final CriteriaBuilder criteriaBuilder, final Condition condition) {
        return criteriaBuilder
                .equal(root.get("manager").get("guid"), UUID.fromString(condition.getValue().toString()));
    }

    private Predicate buildContainsProductPredicate(
            final Root root, final CriteriaBuilder criteriaBuilder, final Condition condition) {
        return criteriaBuilder
                .equal(root.get("product").get("guid"), UUID.fromString(condition.getValue().toString()));
    }
}
