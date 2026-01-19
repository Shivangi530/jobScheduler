package com.task.jobscheduler.dao;

import com.task.jobscheduler.model.enums.JobStatus;
import com.task.jobscheduler.pojo.JobPojo;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface JobRepository extends JpaRepository<JobPojo, Integer> {

    Optional<JobPojo> findByUserIdAndIdempotencyKey(Integer userId, String idempotencyKey);

    long countByUserIdAndStatus(Integer userId, JobStatus status);
    long countByUserIdAndCreatedAtAfter(Integer userId, java.time.ZonedDateTime after);
    
    Optional<JobPojo> findByIdempotencyKey(String idempotencyKey);

    List<JobPojo> findByStatusOrderByCreatedAt(JobStatus status);

    List<JobPojo> findByStatus(JobStatus status);

    @Query("SELECT j FROM JobPojo j WHERE j.status = :status AND (j.leasedAt IS NULL OR j.leasedAt < :threshold)")
    List<JobPojo> findPendingOrExpiredLeases(@Param("status") JobStatus status, @Param("threshold") java.time.ZonedDateTime threshold);
}