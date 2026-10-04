package io.swkoreatech.kosp.common.terms.repository;

import java.util.List;

import org.springframework.data.repository.Repository;

import io.swkoreatech.kosp.common.terms.model.Terms;

/**
 * {@link Terms} 엔티티 데이터 접근 레포지토리.
 */
public interface TermsRepository extends Repository<Terms, Long> {

    List<Terms> findAllByIsActiveTrueOrderByIdAsc();
}
