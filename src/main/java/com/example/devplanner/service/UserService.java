package com.example.devplanner.service;

import com.example.devplanner.entity.UserEntity;
import com.example.devplanner.repository.UserRepository;
import org.apache.catalina.User;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class UserService {
    private final UserRepository userRepository;
    private final BCryptPasswordEncoder passwordEncoder;

    public UserService(UserRepository userRepository, BCryptPasswordEncoder  passwordEncoder) {
        this.passwordEncoder = passwordEncoder;
        this.userRepository = userRepository;
    }

    public UserEntity createUser(String username, String mobileNumber, String email, String role, String password){
//        userRepository.existsByEmail(email);
        if(userRepository.existsByEmail(email)){
            throw new RuntimeException("Email already exist");
        }
        else {
            UserEntity user = new UserEntity();
            user.setEmail(email);
            user.setUserName(username);
            user.setMobileNumber(mobileNumber);
            String encodedpassword = passwordEncoder.encode(password);
            user.setPassword(encodedpassword);
            user.setRole(role);
            userRepository.save(user);
            return user;
        }
    }

    public UserEntity login(String userName , String password){
        UserEntity user = userRepository.findByUserName(userName).orElseThrow(()->new RuntimeException("Invalid username or passwpord"));
        if(!passwordEncoder.matches(password,user.getPassword())){
            throw new RuntimeException("Invalid username or password");
        }
        return user;
    }

    public UserEntity getUserId(Long userId){
        UserEntity user =  userRepository.findById(userId).orElseThrow(()->new RuntimeException("User  not found"));
        return user;
    }

    public UserEntity updateUserInfo(Long userId, String userName, String email, String password, String phoneNumber, String role){
        UserEntity user = userRepository.findById(userId).orElseThrow(()->new RuntimeException("User not found"));
        user.setUserName(userName);
        user.setEmail(email);
        user.setPassword(password);
        user.setMobileNumber(phoneNumber);
        user.setRole(role);
        return userRepository.save(user);
    }
}
