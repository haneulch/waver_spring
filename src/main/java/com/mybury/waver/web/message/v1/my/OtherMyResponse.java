package com.mybury.waver.web.message.v1.my;

import com.mybury.waver.common.code.YesNo;
import com.mybury.waver.domain.Badge;
import com.mybury.waver.domain.User;
import com.mybury.waver.web.message.v1.bucket.BucketResponse;
import io.swagger.v3.oas.annotations.media.Schema;

public record OtherMyResponse(
    long id,
    @Schema(description = "프로필 이미지")
    String imgUrl,
    @Schema(description = "이름")
    String name,
    @Schema(description = "소개")
    String bio,
    @Schema(description = "뱃지 제목")
    String badgeTitle,
    @Schema(description = "팔로잉 수")
    int followingCount,
    @Schema(description = "팔로워 수")
    int followerCount,
    @Schema(description = "내가 팔로우 하고 있는지 여부")
    YesNo isFollowing,
    @Schema(description = "버킷리스트")
    BucketResponse bucketInfo
) {

    public static OtherMyResponse of(User user, Badge selected, int followingCount, int followerCount,
            YesNo isFollowing, BucketResponse visibleBuckets) {
        return new OtherMyResponse(user.getId(), user.getImgUrl(), user.getName(), user.getBio(),
                selected.getBadgeType().getTitle(), followingCount, followerCount, isFollowing,
                visibleBuckets);
    }
}
