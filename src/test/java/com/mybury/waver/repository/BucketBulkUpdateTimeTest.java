package com.mybury.waver.repository;

import com.mybury.waver.domain.Bucket;
import jakarta.persistence.EntityManager;
import java.time.LocalDateTime;
import java.util.List;
import java.util.function.BiConsumer;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest(showSql = false, properties = {
    "spring.datasource.url=jdbc:h2:mem:bulktime;MODE=MySQL;NON_KEYWORDS=USER,VALUE,KEY,TYPE;INIT=CREATE SCHEMA IF NOT EXISTS mybury",
    "spring.datasource.username=sa", "spring.datasource.password=", "spring.jpa.hibernate.ddl-auto=create-drop"
})
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
class BucketBulkUpdateTimeTest {

    @Autowired BucketRepository buckets;
    @Autowired EntityManager em;

    @Test
    void bulkUpdatesStoreGivenUpdatedAt() {
        LocalDateTime time = LocalDateTime.of(2030, 1, 1, 12, 0);
        List<BiConsumer<Long, LocalDateTime>> updates = List.of(
            (id, at) -> buckets.achieve(id, 1L, at),
            (id, at) -> buckets.achieveCancel(id, 1L, at),
            (id, at) -> buckets.reset(id, 1L, at),
            (id, at) -> buckets.complete(id, 1L, at),
            (id, at) -> buckets.updateGoalCount(id, 1L, 3, at));
        Bucket bucket = Bucket.builder().userId(1L).title("time").build();
        em.persist(bucket);
        em.flush();

        for (int i = 0; i < updates.size(); i++) {
            updates.get(i).accept(bucket.getId(), time.plusDays(i));
            em.refresh(bucket);
            assertThat(bucket.getUpdatedAt()).isEqualTo(time.plusDays(i));
        }
    }
}
