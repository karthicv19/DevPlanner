package com.example.devplanner.repository;

import com.example.devplanner.entity.GoalEntity;
import org.springframework.data.jpa.repository.JpaRepository;

public interface GoalRepository extends JpaRepository<GoalEntity , Long> {

}
