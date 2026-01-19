package ro.upb.business.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class AppUserDto {
    String id;

    String username;

    String name;

    int age;
}
