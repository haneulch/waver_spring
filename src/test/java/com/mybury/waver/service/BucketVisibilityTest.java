package com.mybury.waver.service;

import com.mybury.waver.common.code.ContentType;
import com.mybury.waver.common.code.ExposureStatus;
import com.mybury.waver.common.code.PremiumStatus;
import com.mybury.waver.common.code.ResultCode;
import com.mybury.waver.common.code.YesNo;
import com.mybury.waver.domain.Bucket;
import com.mybury.waver.domain.Category;
import com.mybury.waver.domain.User;
import com.mybury.waver.exception.WaverException;
import com.mybury.waver.repository.BucketMemberRepository;
import com.mybury.waver.repository.BucketRepository;
import com.mybury.waver.repository.CategoryRepository;
import com.mybury.waver.repository.FollowRepository;
import com.mybury.waver.repository.FreeTierRepository;
import com.mybury.waver.repository.LikeBucketRepository;
import com.mybury.waver.repository.ReportRepository;
import com.mybury.waver.repository.UserRepository;
import com.mybury.waver.util.FileUploadUtils;
import com.mybury.waver.web.message.v1.bucket.BucketCreateRequest;
import com.mybury.waver.web.message.v1.bucket.BucketDetailResponse;
import com.mybury.waver.web.message.v1.bucket.BucketUpdateRequest;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.context.ApplicationEventPublisher;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class BucketVisibilityTest {

    private final BucketRepository buckets = mock(BucketRepository.class);
    private final UserRepository users = mock(UserRepository.class);
    private final FollowRepository follows = mock(FollowRepository.class);
    private final BucketService service = new BucketService(mock(FileUploadUtils.class), buckets,
            mock(LikeBucketRepository.class), mock(ReportRepository.class), users, mock(FreeTierRepository.class),
            mock(BucketMemberRepository.class), mock(CategoryRepository.class),
            new BucketAccessPolicy(follows), mock(ApplicationEventPublisher.class));
    private Bucket saved;

    @BeforeEach
    void setUp() {
        when(users.findById(1L)).thenReturn(Optional.of(User.builder().id(1L)
                .premiumStatus(PremiumStatus.ACTIVE).build()));
        when(buckets.findForUpdate(10L)).thenAnswer(invocation -> Optional.of(saved));
        when(buckets.findByIdAndDeleted(10L, YesNo.N)).thenAnswer(invocation -> Optional.of(saved));
        when(buckets.save(any(Bucket.class))).thenAnswer(invocation -> {
            saved = invocation.getArgument(0);
            saved.setId(10L);
            saved.setCategory(Category.builder().id(3L).name("default").build());
            saved.setComments(List.of());
            return saved;
        });
    }

    @ParameterizedTest
    @EnumSource(value = ExposureStatus.class, names = "PARTICIPANTS", mode = EnumSource.Mode.EXCLUDE)
    void legacyTogetherCreateIsPublic(ExposureStatus requested) {
        BucketDetailResponse response = service.create(1L, createRequest(requested, "2"));

        assertThat(saved.getExposureStatus()).isEqualTo(ExposureStatus.PUBLIC);
        assertThat(response.exposureStatus()).isEqualTo(ExposureStatus.PUBLIC);
        assertThat(saved.getType()).isEqualTo(ContentType.TOGETHER);
    }

    @ParameterizedTest
    @EnumSource(value = ExposureStatus.class, names = "PARTICIPANTS", mode = EnumSource.Mode.EXCLUDE)
    void regularCreatePreservesRequestedExposure(ExposureStatus requested) {
        BucketDetailResponse response = service.create(1L, createRequest(requested, null));

        assertThat(saved.getExposureStatus()).isEqualTo(requested);
        assertThat(response.exposureStatus()).isEqualTo(requested);
    }

    @ParameterizedTest
    @EnumSource(value = ExposureStatus.class, names = "PARTICIPANTS", mode = EnumSource.Mode.EXCLUDE)
    void legacyTogetherUpdateIsPublic(ExposureStatus requested) {
        saved = existingBucket("2");

        BucketDetailResponse response = service.update(10L, 1L, updateRequest(requested, "2"));

        assertThat(saved.getExposureStatus()).isEqualTo(ExposureStatus.PUBLIC);
        assertThat(response.exposureStatus()).isEqualTo(ExposureStatus.PUBLIC);
    }

    @ParameterizedTest
    @EnumSource(value = ExposureStatus.class, names = "PARTICIPANTS", mode = EnumSource.Mode.EXCLUDE)
    void removingParticipantsRestoresRequestedExposure(ExposureStatus requested) {
        saved = existingBucket("2");
        saved.setType(ContentType.TOGETHER);

        BucketDetailResponse response = service.update(10L, 1L, updateRequest(requested, null));

        assertThat(saved.getExposureStatus()).isEqualTo(requested);
        assertThat(response.exposureStatus()).isEqualTo(requested);
        assertThat(saved.getType()).isEqualTo(ContentType.ORIGINAL);
    }

    @ParameterizedTest
    @EnumSource(value = ExposureStatus.class, names = "PARTICIPANTS", mode = EnumSource.Mode.EXCLUDE)
    void legacyTogetherCopiesArePublic(ExposureStatus sourceExposure) {
        Bucket source = existingBucket("2");
        source.setExposureStatus(sourceExposure);

        Bucket copy = Bucket.copy(source, 3L, 4L);

        assertThat(copy.getExposureStatus()).isEqualTo(ExposureStatus.PUBLIC);
        assertThat(copy.getFriendUserIds()).isEqualTo("2");
    }

    @ParameterizedTest
    @EnumSource(ExposureStatus.class)
    void regularCopiesRemainPrivate(ExposureStatus sourceExposure) {
        Bucket source = existingBucket(null);
        source.setExposureStatus(sourceExposure);

        assertThat(Bucket.copy(source, 3L, 4L).getExposureStatus()).isEqualTo(ExposureStatus.PRIVATE);
    }

    @Test
    void onlyOwnerAndCurrentParticipantsCanReadTheSharedBucket() {
        when(follows.existsByUserIdAndFollowUserId(1L, 4L)).thenReturn(true);
        when(follows.existsByUserIdAndFollowUserId(4L, 1L)).thenReturn(true);

        BucketDetailResponse created = service.create(1L, createRequest(ExposureStatus.PARTICIPANTS, "2, 3"));
        assertThat(created.exposureStatus()).isEqualTo(ExposureStatus.PARTICIPANTS);
        assertThat(service.bucketDetail(10L, 2L).exposureStatus()).isEqualTo(ExposureStatus.PARTICIPANTS);
        assertThat(service.bucketDetail(10L, 3L).exposureStatus()).isEqualTo(ExposureStatus.PARTICIPANTS);
        assertThatThrownBy(() -> service.bucketDetail(10L, 4L))
                .isInstanceOf(WaverException.class).hasMessage(ResultCode.FORBIDDEN.getDescription());

        service.update(10L, 1L, updateRequest(ExposureStatus.PARTICIPANTS, "3"));
        assertThatThrownBy(() -> service.bucketDetail(10L, 2L))
                .isInstanceOf(WaverException.class).hasMessage(ResultCode.FORBIDDEN.getDescription());
        service.update(10L, 1L, updateRequest(ExposureStatus.PUBLIC, "3"));
        assertThat(service.bucketDetail(10L, 4L).exposureStatus()).isEqualTo(ExposureStatus.PUBLIC);
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {"1", "2,x", "0", "2,", "999999999999999999999"})
    void participantsExposureRequiresValidFriendIds(String friends) {
        assertThatThrownBy(() -> service.create(1L, createRequest(ExposureStatus.PARTICIPANTS, friends)))
                .isInstanceOf(WaverException.class).hasMessage(ResultCode.BAD_REQUEST.getDescription());
        saved = existingBucket("2");
        assertThatThrownBy(() -> service.update(10L, 1L, updateRequest(ExposureStatus.PARTICIPANTS, friends)))
                .isInstanceOf(WaverException.class).hasMessage(ResultCode.BAD_REQUEST.getDescription());
    }

    @Test
    void participantOnlyScrapBecomesPersonalAndPrivate() {
        Bucket source = existingBucket("2,3");
        source.setType(ContentType.TOGETHER);
        source.setExposureStatus(ExposureStatus.PARTICIPANTS);
        Bucket copy = Bucket.copy(source, 2L, 4L);

        assertThat(copy.getExposureStatus()).isEqualTo(ExposureStatus.PRIVATE);
        assertThat(copy.getType()).isEqualTo(ContentType.ORIGINAL);
        assertThat(copy.isTogether()).isFalse();
    }

    private Bucket existingBucket(String friendIds) {
        return Bucket.builder().id(10L).userId(1L).title("old").friendUserIds(friendIds)
                .category(Category.builder().id(3L).name("default").build()).comments(List.of()).build();
    }

    private BucketCreateRequest createRequest(ExposureStatus exposure, String friendIds) {
        return new BucketCreateRequest(ContentType.ORIGINAL, exposure, "title", null, null, friendIds,
                YesNo.N, null, 1, 3L, null);
    }

    private BucketUpdateRequest updateRequest(ExposureStatus exposure, String friendIds) {
        return new BucketUpdateRequest(null, exposure, "title", null, null, friendIds,
                YesNo.N, null, 1, 3L, null);
    }
}
