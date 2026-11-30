package com.mybury.waver.repository;

import com.mybury.waver.common.code.ExposureStatus;
import com.mybury.waver.common.code.YesNo;
import com.mybury.waver.domain.Bucket;
import com.mybury.waver.domain.BucketMember;
import com.mybury.waver.domain.Follow;
import jakarta.persistence.EntityManager;
import com.mybury.waver.web.message.v1.bucket.BucketRequest;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.data.domain.Sort;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest(showSql = false, properties = {
    "spring.datasource.url=jdbc:h2:mem:participants;MODE=MySQL;NON_KEYWORDS=USER,VALUE,KEY,TYPE;INIT=CREATE SCHEMA IF NOT EXISTS mybury",
    "spring.datasource.username=sa", "spring.datasource.password=", "spring.jpa.hibernate.ddl-auto=create-drop"
})
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
class ParticipantVisibilityQueryTest {

    @Autowired BucketRepository buckets;
    @Autowired EntityManager em;

    @Test
    void sharedBucketIsVisibleToOwnerAndMembersAcrossProfilesFeedAndSearch() {
        Bucket shared = bucket(1, ExposureStatus.PARTICIPANTS);
        shared.setFriendUserIds("2,3");
        em.persist(BucketMember.of(shared.getId(), 1L, null));
        BucketMember second = BucketMember.of(shared.getId(), 2L, null);
        em.persist(second);
        em.persist(BucketMember.of(shared.getId(), 3L, null));
        follow(1, 4);
        follow(4, 1);

        BucketRequest mine = new BucketRequest(null, null, null, null, null, null, YesNo.Y, null, null, null, null, null);
        assertThat(buckets.findBucket(4L, mine)).isEmpty();
        for (long viewer : List.of(1L, 2L, 3L)) {
            assertThat(buckets.findBucket(viewer, mine)).containsExactly(shared);
            assertThat(buckets.findProfile(2, viewer, Sort.unsorted())).containsExactly(shared);
            assertThat(buckets.search(viewer, "visibility", List.of())).containsExactly(shared);
        }
        assertThat(feed(2)).containsExactly(shared);
        assertThat(feed(1)).isEmpty();
        assertThat(feed(4)).isEmpty();
        assertThat(buckets.findProfile(2, 4, Sort.unsorted())).isEmpty();
        assertThat(buckets.search(4, "visibility", List.of())).isEmpty();
        assertThat(buckets.search(2, "visibility", List.of(shared.getId()))).isEmpty();

        em.remove(second);
        shared.setFriendUserIds("3");
        assertThat(feed(2)).isEmpty();
        assertThat(buckets.findProfile(1, 2, Sort.unsorted())).isEmpty();
        assertThat(buckets.findProfile(2, 2, Sort.unsorted())).isEmpty();
        assertThat(buckets.search(2, "visibility", List.of())).isEmpty();
    }

    @Test
    void existingPublicPrivateAndMutualFollowerRulesArePreserved() {
        Bucket open = bucket(1, ExposureStatus.PUBLIC);
        Bucket mutual = bucket(1, ExposureStatus.FOLLOWER);
        Bucket privateBucket = bucket(1, ExposureStatus.PRIVATE);
        bucket(1, ExposureStatus.PUBLIC).setDeleted(YesNo.Y);
        follow(2, 1);
        follow(1, 3);

        assertThat(buckets.findProfile(1, 3, Sort.unsorted())).containsExactly(open);
        assertThat(feed(2)).containsExactly(open);
        assertThat(buckets.findProfile(1, 2, Sort.unsorted())).containsExactly(open);
        follow(1, 2);
        assertThat(feed(2)).containsExactly(mutual, open);
        assertThat(buckets.findProfile(1, 2, Sort.unsorted())).containsExactlyInAnyOrder(mutual, open);
        assertThat(buckets.search(2, "visibility", List.of())).containsExactly(open);
        assertThat(buckets.findProfile(1, 1, Sort.by(Sort.Direction.DESC, "id")))
                .containsExactly(privateBucket, mutual, open);
    }

    private Bucket bucket(long owner, ExposureStatus exposure) {
        Bucket bucket = Bucket.builder().userId(owner).title("visibility").exposureStatus(exposure).build();
        em.persist(bucket);
        return bucket;
    }

    private void follow(long from, long to) {
        em.persist(Follow.builder().userId(from).followUserId(to).build());
    }

    private List<Bucket> feed(long userId) {
        return buckets.findFeed(List.of(), userId, null, List.of());
    }
}
