package ro.upb.business.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class WishlistDto {
    String id;

    String userId;

    String title;

    String description;

    String url;
}
