package ro.upb.database;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import ro.upb.database.dto.AppUserDto;
import ro.upb.database.dto.CreateLetterDto;
import ro.upb.database.dto.CreateUserWishlistElementDto;
import ro.upb.database.entity.AppUserWishlist;
import ro.upb.database.entity.Letter;
import ro.upb.database.repository.AppUserRepository;
import ro.upb.database.repository.AppUserWishListRepository;
import ro.upb.database.repository.LetterRepository;

import java.util.List;
import java.util.UUID;

@Transactional
@RestController
@RequiredArgsConstructor
public class MainController {

    private static final Logger log = LoggerFactory.getLogger(MainController.class);
    private final LetterRepository letterRepository;
    private final AppUserRepository appUserRepository;
    private final AppUserWishListRepository appUserWishListRepository;

    @GetMapping("/users/all")
    public List<AppUserDto> getAllAppUsers() {
        log.info("Trying to get all users");
        return appUserRepository.getAllAppUserDtos();
    }

    @GetMapping("/letters/all")
    public List<Letter> getAllLetters() {
        log.info("Trying to get all letters");
        return letterRepository.getAll();
    }

    @GetMapping("/letters/all/{appUserId}")
    public List<Letter> getAllLettersByAppUserId(@PathVariable String appUserId) {
        log.info("Trying to get all letters by app user id {}", appUserId);
        return letterRepository.getAllByAppUserId(appUserId);
    }

    @GetMapping("/letters/{letterId}")
    public Letter getLetterById(@PathVariable String letterId) {
        log.info("Trying to get letter by id {}", letterId);
        return letterRepository.findById(letterId).orElse(null);
    }

    @DeleteMapping("/letters/{letterId}")
    public void deleteLetterById(@PathVariable String letterId) {
        log.info("Trying delete letter by id {}", letterId);
        letterRepository.deleteById(letterId);
    }

    @PostMapping("/letters/create")
    public ResponseEntity<String> createLetter(@RequestBody CreateLetterDto createLetterDto) {
        log.info("Trying to create letter");
        Letter letter = new Letter();
        letter.setLetterText(createLetterDto.getText());
        letter.setOpen(false);
        letter.setId(UUID.randomUUID().toString());
        letter.setAppUserId(createLetterDto.getAppUserId());
        letterRepository.save(letter);
        return ResponseEntity.ok("Letter successfully created");
    }

    @PostMapping("/letters/open/{letterId}")
    public ResponseEntity<String> openLetter(@PathVariable String letterId) {
        log.info("Trying to open letter with id {}", letterId);
        letterRepository.openLetterById(letterId);
        return ResponseEntity.ok("Letter successfully opened");
    }

    @GetMapping("/wishlist/{appUserId}")
    public List<AppUserWishlist> getUserWishlist(@PathVariable String appUserId) {
        log.info("Trying to get app user wishlist with app user id {}", appUserId);
        return appUserWishListRepository.findByUserId(appUserId);
    }

    @GetMapping("/wishlist/item/{itemId}")
    public AppUserWishlist getWishlistItem(@PathVariable String itemId) {
        log.info("Trying to get wishlist item with  id {}", itemId);
        log.info("Item:", appUserWishListRepository.findById(itemId).orElse(null));
        return appUserWishListRepository.findById(itemId).orElse(null);
    }


    @PostMapping("/wishlist/{appUserId}")
    public ResponseEntity<AppUserWishlist> createWishlistElement(@PathVariable String appUserId, @RequestBody CreateUserWishlistElementDto createUserWishlistElementDto) {
        AppUserWishlist appUserWishlist = new AppUserWishlist();
        appUserWishlist.setUserId(appUserId);
        appUserWishlist.setDescription(createUserWishlistElementDto.getDescription());
        appUserWishlist.setTitle(createUserWishlistElementDto.getTitle());
        appUserWishlist.setId(UUID.randomUUID().toString());
        appUserWishlist.setUrl(createUserWishlistElementDto.getUrl());
        appUserWishListRepository.save(appUserWishlist);
        return ResponseEntity.ok(appUserWishlist);
    }

    @DeleteMapping("/wishlist/{id}")
    public ResponseEntity<String> deleteWishlistElement(@PathVariable String id) {
        log.info("Trying to delete wishlist with id {}", id);
        appUserWishListRepository.deleteById(id);
        return ResponseEntity.ok("Wishlist element successfully deleted");
    }
}
