package ro.upb.database.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import ro.upb.database.entity.AppUserWishlist;

import java.util.List;

public interface AppUserWishListRepository extends JpaRepository<AppUserWishlist, String> {
    List<AppUserWishlist> findByUserId(String appUserId);
}
