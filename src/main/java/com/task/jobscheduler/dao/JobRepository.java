package com.task.jobscheduler.dao;

import com.task.jobscheduler.model.enums.JobStatus;
import com.task.jobscheduler.pojo.JobPojo;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.ZonedDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface JobRepository extends JpaRepository<JobPojo, Integer> {

    Optional<JobPojo> findByUserIdAndIdempotencyKey(Integer userId, String idempotencyKey);

    long countByUserIdAndStatus(Integer userId, JobStatus status);
    long countByUserIdAndCreatedAtAfter(Integer userId, ZonedDateTime after);
    
    Optional<JobPojo> findByIdempotencyKey(String idempotencyKey);

    List<JobPojo> findTop5ByStatusOrderByCreatedAtAsc(JobStatus status);

    List<JobPojo> findByStatus(JobStatus status);

    List<JobPojo> findByUserId(Integer userId);

    List<JobPojo> findByUserIdAndStatus(Integer userId, JobStatus status);

    @Modifying
    @Query("update JobPojo j set j.status = 'RUNNING', j.leasedAt = :now where j.id = :jobId and j.status = 'PENDING'")
    int leaseJobById(@Param("jobId") Integer jobId, @Param("now") ZonedDateTime now);

    @Query("select j from JobPojo j where j.status = :status or (j.status = 'RUNNING' and j.leasedAt < :threshold) order by j.createdAt")
    List<JobPojo> findPendingOrExpiredLeases(@Param("status") JobStatus status, @Param("threshold") ZonedDateTime threshold);
}