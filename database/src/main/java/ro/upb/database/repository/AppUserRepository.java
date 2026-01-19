package ro.upb.database.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import ro.upb.database.dto.AppUserDto;
import ro.upb.database.entity.AppUser;

import java.util.List;

public interface AppUserRepository extends JpaRepository<AppUser, String> {
    @Query("select new ro.upb.database.dto.AppUserDto(au.username, au.name, au.age) from AppUser au")
    List<AppUserDto> getAllAppUserDtos();
}
