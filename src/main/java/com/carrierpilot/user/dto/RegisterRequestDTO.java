package com.carrierpilot.user.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public class RegisterRequestDTO {
	@NotBlank(message = "Email Id Required")
	@Email(message = "please give  valid EmailId format")
	private String email;
	@NotBlank(message = "Password Is Required")
	@Size(min=8,message = "Plase give Unique Password atleast 8 Chars")
	private String password;
	public String getEmail() {
		return email;
	}
	public String getPassword() {
		return password;
	}
	public void setEmail(String email) {
		this.email = email;
	}
	public void setPassword(String password) {
		this.password = password;
	}
	public RegisterRequestDTO() {
		// TODO Auto-generated constructor stub
	}
	public RegisterRequestDTO(String email, String password) {
		super();
		this.email = email;
		this.password = password;
	}

}
