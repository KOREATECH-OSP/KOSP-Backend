package io.swkoreatech.kosp.common.terms.model;

import io.swkoreatech.kosp.common.model.BaseEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import lombok.AccessLevel;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

/**
 * 약관 문서 엔티티.
 *
 * <p>약관 종류({@link TermsType})별 버전 문서를 관리한다.
 * 현재 유효한 약관은 {@code isActive = true} 인 레코드이며, 종류별로 1개만 존재한다
 * (DB partial unique index {@code uidx_terms_active_type}로 보장).</p>
 */
@Getter
@Entity
@Table(
    name = "terms",
    uniqueConstraints = @UniqueConstraint(name = "uc_terms_type_version", columnNames = {"type", "version"})
)
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Terms extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Enumerated(EnumType.STRING)
    @Column(name = "type", nullable = false, length = 20)
    private TermsType type;

    @Column(name = "version", nullable = false, length = 20)
    private String version;

    @Column(name = "title", nullable = false, length = 200)
    private String title;

    @Column(name = "content", nullable = false, columnDefinition = "TEXT")
    private String content;

    @Column(name = "is_active", nullable = false)
    private boolean isActive;

    @Builder
    private Terms(TermsType type, String version, String title, String content, boolean isActive) {
        this.type = type;
        this.version = version;
        this.title = title;
        this.content = content;
        this.isActive = isActive;
    }
}
