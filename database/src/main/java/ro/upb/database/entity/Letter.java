package ro.upb.database.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import lombok.Data;

@Data
@Entity
public class Letter {
    @Id
    String id;

    @Column(length = 10485760)
    String letterText;

    String appUserId;

    boolean isOpen;
}
