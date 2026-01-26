package com.task.jobscheduler.dao;

import com.task.jobscheduler.pojo.UserPojo;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface UserRepository extends JpaRepository<UserPojo,Integer> {
    Optional<UserPojo> findByApiKey(String apiKey);
    Optional<UserPojo> findByUsername(String username);
}
