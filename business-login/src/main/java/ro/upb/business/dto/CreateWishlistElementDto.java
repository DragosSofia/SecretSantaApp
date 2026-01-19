package ro.upb.business.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class CreateWishlistElementDto {
    String title;

    String description;

    String url;
}
