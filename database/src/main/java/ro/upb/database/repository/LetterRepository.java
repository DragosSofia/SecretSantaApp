package ro.upb.database.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import ro.upb.database.entity.Letter;

import java.util.List;

public interface LetterRepository extends JpaRepository<Letter, String> {
    @Query("select l from Letter l")
    List<Letter> getAll();

    List<Letter> getAllByAppUserId(String appUserId);

    @Modifying
    @Query("update Letter l set l.isOpen = true where l.id = ?1")
    void openLetterById(String letterId);
}


