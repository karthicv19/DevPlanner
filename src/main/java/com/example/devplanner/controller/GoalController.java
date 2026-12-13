package com.example.devplanner.controller;

import com.example.devplanner.DTO.GoalRequestDTO;
import com.example.devplanner.entity.GoalEntity;
import com.example.devplanner.service.GoalService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

import static org.springframework.data.jpa.domain.AbstractPersistable_.id;

//@RestController
public class GoalController {
//    private  final GoalService goalService;
//
//    public GoalController(GoalService goalService){
//        this.goalService = goalService;
//    }
//
//    @GetMapping("/get-Goal")
//    public List<GoalEntity> getAllGoal(){
//        return goalService.getGoal();
//    }
//
//    @GetMapping("/get-Goal/{id}")
//    public GoalEntity getGoalById(@PathVariable Long id){
//        return goalService.getGoalById(id);
//    }
//
//    @PostMapping("/create-goal")
//    public GoalEntity createGoal(@RequestBody GoalRequestDTO request){
//        return goalService.createGoal(request.getTitle(),request.getDescription(),request.getStatus(),request.getUserId());
//    }
//
//    @PutMapping("/update-goal/{id}")
//    public GoalEntity updateGoal(@PathVariable Long id , @RequestBody GoalRequestDTO request){
//        return goalService.updateGoal(id, request.getTitle(), request.getDescription(), request.getStatus());
//    }
//
//    @DeleteMapping("/delete-goal/{id}")
//    public String deleteGoal(@PathVariable Long id){
//        goalService.deleteGoal(id);
//        return "Goal deleted Success fully";
//    }

}
