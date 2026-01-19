package ro.upb.business.dto;

import lombok.Data;

@Data
public class RegisterDto {
    String username;
    String email;
    String password;
    String role;
}
