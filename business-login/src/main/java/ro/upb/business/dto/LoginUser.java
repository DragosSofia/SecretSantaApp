package ro.upb.business.dto;

import lombok.Data;

@Data
public class LoginUser {
    private int id;
    private String username;
    private String email;
    private String role;
}
