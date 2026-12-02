package io.swkoreatech.kosp.domain.analytics.model;

import java.time.Instant;

import jakarta.persistence.Column;
import jakarta.persistence.EmbeddedId;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "user_daily_visits")
@Getter
@NoArgsConstructor
public class UserDailyVisit {

    @EmbeddedId
    private UserDailyVisitId id;

    @Column(name = "first_seen_at_utc", nullable = false, updatable = false)
    private Instant firstSeenAtUtc;

    public static UserDailyVisit of(UserDailyVisitId id, Instant firstSeenAtUtc) {
        UserDailyVisit visit = new UserDailyVisit();
        visit.id = id;
        visit.firstSeenAtUtc = firstSeenAtUtc;
        return visit;
    }
}
