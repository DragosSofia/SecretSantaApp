package ro.upb.database.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import lombok.Data;

@Data
@Entity
public class AppUserWishlist {
    @Id
    String id;

    String userId;

    String title;

    String description;

    String url;
}
