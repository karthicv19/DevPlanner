package com.example.devplanner.DTO;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
public class UserInfoDTO {
	private Long userId;
	private String fullName;
	private String email;
}
