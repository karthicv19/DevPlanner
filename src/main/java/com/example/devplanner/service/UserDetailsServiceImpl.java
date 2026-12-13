package com.example.devplanner.service;

import com.example.devplanner.entity.UserEntity;
import com.example.devplanner.repository.UserRepository;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

@Service
public class UserDetailsServiceImpl implements UserDetailsService {
	private final UserRepository userRepository;

	public UserDetailsServiceImpl(
			UserRepository userRepository) {
		this.userRepository = userRepository;
	}

	@Override
	public UserDetails loadUserByUsername(String email) {

		UserEntity user = userRepository
				.findByEmailIgnoreCase(email.trim())
				.orElseThrow(() ->
						new UsernameNotFoundException(
								"User not found"
						)
				);

		return User.builder()
				.username(user.getEmail())
				.password(user.getPasswordHash())
				.disabled(!Boolean.TRUE.equals(user.getEnabled()))
				.authorities("USER")
				.build();
	}
}
