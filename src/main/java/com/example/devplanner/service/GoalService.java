package com.example.devplanner.service;

import com.example.devplanner.entity.GoalEntity;
import com.example.devplanner.entity.UserEntity;
import com.example.devplanner.repository.GoalRepository;
import com.example.devplanner.repository.UserRepository;
import org.springframework.stereotype.Service;

import java.util.List;

//@Service
public class GoalService {
//    private final GoalRepository goalRepository;
//    private final UserRepository userRepository;
//
//    public GoalService(GoalRepository goalRepository, UserRepository userRepository) {
//        this.goalRepository = goalRepository;
//        this.userRepository = userRepository;
//    }
//
//    public UserEntity findById(Long userId){
//        UserEntity user = userRepository.findById(userId).orElseThrow(()->new RuntimeException("User Not Found"));
//        return user;
//    }
//
//    public GoalEntity createGoal(String title, String description, String status, Long userId){
//    UserEntity user = findById(userId);
//    GoalEntity goal = new GoalEntity();
//    goal.setTitle(title);
//    goal.setDescription(description);
//    goal.setStatus(status);
//    goal.setUser(user);
//    goalRepository.save(goal);
//    return goal;
//    }
//
//    public List<GoalEntity> getGoal(){
//        return goalRepository.findAll();
//    }
//
//    public  GoalEntity getGoalById(Long goalId){
//        return goalRepository.findById(goalId).orElseThrow(()-> new RuntimeException("Goal not found"));
//    }
//
//    public GoalEntity updateGoal(Long goalId, String newtitle, String newDescription, String newStatus){
//        GoalEntity goal = getGoalById(goalId);
//        goal.setTitle(newtitle);
//        goal.setDescription(newDescription);
//        goal.setStatus(newStatus);
//        goalRepository.save(goal);
//        return goal;
//    }
//
//    public void deleteGoal(Long goalId){
//        GoalEntity goal = getGoalById(goalId);
//        goalRepository.delete(goal);
//    }

}
