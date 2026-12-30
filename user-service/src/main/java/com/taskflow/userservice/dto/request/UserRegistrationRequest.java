package com.taskflow.userservice.dto.request;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class UserRegistrationRequest
{
    @NotBlank(message = "Email is required")
    @Email(message = "Enter a valid email address")
    @Size(max = 255)
    private String userEmail;

    @NotBlank(message = "Password is required")
    @Size(min = 8, max = 72, message = "Password must contain between 8 and 72 characters")
    private String userPassword;

    @NotBlank(message = "First name is required")
    @Size(max = 100)
    private String userFirstName;

    @NotBlank(message = "Last name is required")
    @Size(max = 100)
    private String userLastName;
}
