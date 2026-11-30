package com.mybury.waver.repository;

import com.mybury.waver.domain.Bucket;
import com.mybury.waver.domain.BucketMember;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Function;
import java.util.stream.Collectors;
import org.springframework.data.jpa.repository.JpaRepository;

public interface BucketMemberRepository extends JpaRepository<BucketMember, Long> {

  List<BucketMember> findByBucketId(Long bucketId);

  Optional<BucketMember> findByBucketIdAndUserId(Long bucketId, Long userId);

  List<BucketMember> findByUserIdAndBucketIdIn(Long userId, List<Long> bucketIds);

  default Map<Long, BucketMember> membersByBucketId(long userId, List<Bucket> buckets) {
    List<Long> ids = buckets.stream().filter(Bucket::isTogether).map(Bucket::getId).toList();
    return ids.isEmpty() ? Map.of() : findByUserIdAndBucketIdIn(userId, ids).stream()
        .collect(Collectors.toMap(BucketMember::getBucketId, Function.identity()));
  }
}
