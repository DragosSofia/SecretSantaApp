package ro.upb.database.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Data;

@Data
@Entity
@Table(name="UsersInDb")
public class AppUser {
    @Id
    String id;

    @Column(length = 10485760)
    String username;

    @Column(length = 10485760)
    String password;

    @Column(length = 10485760)
    String name;

    String role;

    int age;
}
