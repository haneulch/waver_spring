package com.mybury.waver.web.message.v1.my;

import com.mybury.waver.domain.Badge;
import com.mybury.waver.domain.User;
import com.mybury.waver.util.FileImageUtils;
import com.mybury.waver.web.message.v1.bucket.BucketResponse;

import static com.mybury.waver.common.code.BadgeStep.getImgUrl;

public record MyResponse(
    long id,
    String imgUrl,
    String name,
    String bio,
    String badgeTitle,
    String badgeImgUrl,
    int followingCount,
    int followerCount,
    BucketResponse bucketInfo
) {

    public static MyResponse of(User user, Badge selected, int followingCount, int followerCount,
            BucketResponse buckets) {
        return new MyResponse(user.getId(), FileImageUtils.imagePath(user.getImgUrl()), user.getName(), user.getBio(),
                selected.getBadgeType().getTitle(), getImgUrl(selected.getBadgeStep(), selected.getBadgeType()),
                followingCount, followerCount, buckets);
    }
}
