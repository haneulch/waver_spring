package com.mybury.waver.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.mybury.waver.common.code.BucketStatus;
import com.mybury.waver.common.code.ExposureStatus;
import com.mybury.waver.common.code.YesNo;
import com.mybury.waver.domain.Badge;
import com.mybury.waver.domain.BadgeType;
import com.mybury.waver.domain.Bucket;
import com.mybury.waver.domain.User;
import com.mybury.waver.repository.BadgeRepository;
import com.mybury.waver.repository.BucketRepository;
import com.mybury.waver.repository.FollowRepository;
import com.mybury.waver.repository.BucketMemberRepository;
import com.mybury.waver.domain.BucketMember;
import org.springframework.data.domain.Sort;
import java.util.Map;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;


import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class MyServicePrivacyTest {

    private final FollowRepository follows = mock(FollowRepository.class);
    private final BadgeRepository badges = mock(BadgeRepository.class);
    private final BucketRepository buckets = mock(BucketRepository.class);
    private final BucketMemberRepository members = mock(BucketMemberRepository.class);
    private final MyService service = new MyService(buckets, follows, badges, members);

    @BeforeEach
    void setUp() {
        User owner = User.builder().id(1L).build();
        Badge selected = Badge.builder().user(owner).badgeType(BadgeType.builder().title("badge").build()).build();
        when(badges.findByUserIdAndSelectYn(1L, YesNo.Y)).thenReturn(java.util.Optional.of(selected));
    }

    @Test
    void profileUsesVisibleBucketsAndDisplaysProfileOwnersProgress() {
        Bucket shared = bucket(10L, ExposureStatus.PARTICIPANTS, YesNo.N, BucketStatus.PROGRESS);
        List<Bucket> visible = List.of(shared);
        when(buckets.findProfile(1L, 2L, Sort.unsorted())).thenReturn(visible);
        when(members.membersByBucketId(1L, visible)).thenReturn(Map.of(10L, BucketMember.builder()
                .userId(1L).bucketId(10L).status(BucketStatus.COMPLETE).userCount(3).build()));

        JsonNode info = new ObjectMapper().valueToTree(service.getOther(1L, 2L)).path("bucketInfo");

        assertThat(info.path("bucketlist").findValuesAsText("id")).containsExactly("10");
        assertThat(info.path("bucketlist").get(0).path("userCount").asInt()).isEqualTo(3);
        assertThat(info.path("totalCount").asInt()).isOne();
        assertThat(info.path("completedCount").asInt()).isOne();
        assertThat(info.path("progressCount").asInt()).isZero();
    }

    private Bucket bucket(long id, ExposureStatus exposure, YesNo deleted, BucketStatus status) {
        return Bucket.builder().id(id).userId(1L).title("bucket").exposureStatus(exposure)
                .deleted(deleted).status(status).build();
    }
}
