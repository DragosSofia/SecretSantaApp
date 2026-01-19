package ro.upb.database.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class CreateUserWishlistElementDto {
    String title;

    String url;

    String description;
}
