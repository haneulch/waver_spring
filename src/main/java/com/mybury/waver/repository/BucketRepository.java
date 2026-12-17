package com.mybury.waver.repository;

import com.mybury.waver.common.code.YesNo;
import com.mybury.waver.domain.Bucket;
import com.mybury.waver.domain.vo.BucketGoalCount;
import jakarta.persistence.LockModeType;
import jakarta.transaction.Transactional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface BucketRepository extends JpaRepository<Bucket, Long>, BucketRepositoryCustom {

  List<Bucket> findByUserId(Long userId);

  @Modifying
  @Transactional
  @Query(value = "UPDATE Bucket SET deleted = com.mybury.waver.common.code.YesNo.Y WHERE id = :id AND deleted = com.mybury.waver.common.code.YesNo.N")
  void markDeletedById(long id);

  @Modifying
  @Transactional
  @Query(value = "UPDATE Bucket SET likeCount = likeCount + :count WHERE id = :id")
  void updateLike(long id, int count);

  @Query("SELECT bucket FROM Bucket bucket LEFT JOIN FETCH bucket.category WHERE bucket.id = :id AND bucket.deleted = :deleted")
  Optional<Bucket> findByIdAndDeleted(Long id, YesNo deleted);

  @Lock(LockModeType.PESSIMISTIC_WRITE)
  @Query("SELECT b FROM Bucket b WHERE b.id = :id AND b.deleted = com.mybury.waver.common.code.YesNo.N")
  Optional<Bucket> findForUpdate(long id);

  Optional<Bucket> findByIdAndDeletedAndScrapYn(Long id, YesNo deleted, YesNo scrapYn);

  @Query("SELECT userId FROM Bucket WHERE id = :id")
  Long findUserIdById(long id);

  @Modifying
  @Transactional
  @Query(value = "UPDATE Bucket SET deleted = com.mybury.waver.common.code.YesNo.Y WHERE id = :id AND userId = :userId")
  void deleteBucket(long id, long userId);

  // 벌크 UPDATE는 @LastModifiedDate를 타지 않으므로 updatedAt을 직접 넘긴다 (업데이트순 정렬 기준)
  @Modifying
  @Transactional
  @Query(value = "UPDATE Bucket SET userCount = userCount + 1, updatedAt = :updatedAt WHERE id = :id AND userId = :userId")
  void achieve(long id, long userId, LocalDateTime updatedAt);

  @Modifying
  @Transactional
  @Query(value = "UPDATE Bucket SET userCount = userCount - 1, status = 'PROGRESS', completedDate = null, updatedAt = :updatedAt WHERE id = :id AND userId = :userId")
  void achieveCancel(long id, long userId, LocalDateTime updatedAt);

  @Modifying
  @Transactional
  @Query(value = "UPDATE Bucket SET userCount = 0, status = 'PROGRESS', completedDate = null, updatedAt = :updatedAt WHERE id = :id AND userId = :userId")
  void reset(long id, long userId, LocalDateTime updatedAt);

  @Modifying
  @Transactional
  @Query(value = "UPDATE Bucket SET userCount = goalCount, status = 'COMPLETE', completedDate = NOW(), updatedAt = :updatedAt WHERE id = :id AND userId = :userId")
  void complete(long id, long userId, LocalDateTime updatedAt);

  @Modifying
  @Transactional
  @Query(value = "UPDATE Bucket SET goalCount = :goalCount, updatedAt = :updatedAt WHERE id = :id AND userId = :userId")
  void updateGoalCount(long id, long userId, int goalCount, LocalDateTime updatedAt);

  Optional<BucketGoalCount> findByIdAndUserId(long id, long userId);

  int countByUserIdAndDeleted(long userId, YesNo deleted);

  @Modifying
  @Transactional
  @Query(value = "UPDATE Bucket SET deleted = com.mybury.waver.common.code.YesNo.Y WHERE userId = :userId")
  void deleteBucketForWithdraw(long userId);
}
