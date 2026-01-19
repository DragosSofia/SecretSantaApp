package ro.upb.business;

import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.*;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.RestTemplate;
import ro.upb.business.dto.*;

import javax.swing.text.html.parser.Entity;
import java.util.List;
import java.util.Objects;

@Slf4j
@Controller
@RequiredArgsConstructor
public class HomeController {

    private final TokenService tokenService;

    @PostMapping("/register")
    public ResponseEntity<String> register(@RequestBody RegisterDto registerDto) {
        String rez = tokenService.register(registerDto);



        if(rez.equals("Failed to register!")){
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(rez);
        }else{
            return ResponseEntity.status(HttpStatus.OK).body(rez);
        }
    }

    @GetMapping("/me")
    public ResponseEntity<LoginUser> currentUser(HttpServletRequest request) {
        String token = tokenService.getToken(request);
        LoginUser rez = tokenService.getConnectedUser(token);

        if(rez.equals("Failed to register!")){
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(rez);
        }else{
            return ResponseEntity.status(HttpStatus.OK).body(rez);
        }
    }



    @PostMapping("/token")
    public ResponseEntity<String> token(@RequestBody LoginDto login) {
        String rez = tokenService.login(login);

        if(rez.equals("Failed to login!")){
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(rez);
        }else{
            return ResponseEntity.status(HttpStatus.OK).body(rez);
        }

    }

    //    public String authServiceURL = "http://auth-santa-service:8000";
    @Value("${myapp.authMicroserviceUrl}")
    public String authServiceURL;
    @Value("${myapp.databaseMicroserviceUrl}")
    private String databaseMicroserviceUrl;


    @GetMapping("/users/all")
    public ResponseEntity<List<AppUserDto>> getAllAppUsers(Model model, HttpServletRequest request) {

        String token = tokenService.getToken(request);
        LoginUser user = tokenService.getConnectedUser(token);

        if (token.equals("No token found!")) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(null);
        }
        if(Objects.equals(user.getRole(), "child")){
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(null);
        }

        RestTemplate restTemplate = new RestTemplate();

        String url = authServiceURL + "/users/all";

        ResponseEntity<List<AppUserDto>> response = restTemplate.exchange(
                url,
                HttpMethod.GET,
                null,
                new ParameterizedTypeReference<>() {
                }
        );

        List<AppUserDto> appUsers = response.getBody();

        if (appUsers != null) {
            appUsers.forEach(System.out::println);
        }

        model.addAttribute("users", appUsers);

        return ResponseEntity.ok().body(appUsers);
    }

    @GetMapping("/letters/all")
    public ResponseEntity<List<LetterDto>> getAllLetters(Model model, HttpServletRequest request) {

        String token = tokenService.getToken(request);
        LoginUser user = tokenService.getConnectedUser(token);

        System.out.println("token: " + token);
        System.out.println("user: " + user);


        if (token.equals("No token found!")) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(null);
        }
        if(Objects.equals(user.getRole(), "child")){
            return null;
        }

        RestTemplate restTemplate = new RestTemplate();

        String url = databaseMicroserviceUrl + "/letters/all";

        ResponseEntity<List<LetterDto>> response = restTemplate.exchange(
                url,
                HttpMethod.GET,
                null,
                new ParameterizedTypeReference<>() {
                }
        );

        List<LetterDto> letters = response.getBody();

        if (letters != null) {
            letters.forEach(System.out::println);
        }

        assert letters != null;
        letters.forEach(letter ->{
           letter.setUserName( tokenService.getUser(letter.getAppUserId()).getUsername());
        }
        );

        return ResponseEntity.status(HttpStatus.OK).body(letters);
    }

    @DeleteMapping("/letters/{letterId}")
    public ResponseEntity<List<LetterDto>> deleteLetterById(@PathVariable String letterId, HttpServletRequest request) {
        String token = tokenService.getToken(request);
        LoginUser user = tokenService.getConnectedUser(token);

        log.info("Retriving letter from DB service");

        RestTemplate restTemplate = new RestTemplate();

        String url = databaseMicroserviceUrl + "/letters/" + letterId;

        ResponseEntity<LetterDto> response = restTemplate.exchange(
                url,
                HttpMethod.GET,
                null,
                new ParameterizedTypeReference<>() {
                }
        );

        LetterDto letter = response.getBody();

        if(letter == null){
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(null);
        }

        if(Objects.equals(user.getRole(), "child") && user.getId()!= Integer.parseInt(letter.getAppUserId())){
            return null;
        }

        log.info("Deleting letter from DB service");

        restTemplate = new RestTemplate();

        url = databaseMicroserviceUrl + "/letters/" + letterId;

        ResponseEntity<?> responseDelete = restTemplate.exchange(
                url,
                HttpMethod.DELETE,
                null,
                new ParameterizedTypeReference<>() {
                }
        );

        return ResponseEntity.ok(null);

    }

    @GetMapping("/letters/all/{appUserId}")
    public ResponseEntity<List<LetterDto>> getAllLettersByAppUserId(@PathVariable String appUserId, Model model, HttpServletRequest request) {
        String token = tokenService.getToken(request);
        LoginUser user = tokenService.getConnectedUser(token);

        if(Objects.equals(user.getRole(), "child") && user.getId()!= Integer.parseInt(appUserId)){
            return null;
        }

        log.info("Retriving letters from DB service");

        RestTemplate restTemplate = new RestTemplate();

        String url = databaseMicroserviceUrl + "/letters/all/" + appUserId;

        ResponseEntity<List<LetterDto>> response = restTemplate.exchange(
                url,
                HttpMethod.GET,
                null,
                new ParameterizedTypeReference<>() {
                }
        );

        List<LetterDto> letters = response.getBody();

        if (letters != null) {
            letters.forEach(System.out::println);
        }

        model.addAttribute("letters", letters);

        return ResponseEntity.ok(letters);
    }

    @PostMapping("/letters/create")
    public ResponseEntity<String> createLetter(@RequestBody CreateLetterDto createLetterDto, HttpServletRequest request) {
        String token = tokenService.getToken(request);
        LoginUser user = tokenService.getConnectedUser(token);

        createLetterDto.setAppUserId(String.valueOf(user.getId()));

        RestTemplate restTemplate = new RestTemplate();

        String externalApiUrl = databaseMicroserviceUrl + "/letters/create";

        HttpHeaders headers = new HttpHeaders();
        headers.set("Content-Type", "application/json");

        HttpEntity<CreateLetterDto> entity = new HttpEntity<>(createLetterDto, headers);

        try {
            ResponseEntity<String> response = restTemplate.exchange(
                    externalApiUrl,
                    HttpMethod.POST,
                    entity,
                    String.class
            );

            if (response.getStatusCode().is2xxSuccessful()) {
                return ResponseEntity.ok("Letter successfully created and sent to external API!");
            } else {
                return ResponseEntity.status(response.getStatusCode()).body("Failed to send letter to external API.");
            }
        } catch (Exception e) {
            return ResponseEntity.status(500).body("Error while communicating with external API: " + e.getMessage());
        }
    }

    @PostMapping("/letters/open/{letterId}")
    public ResponseEntity<String> openLetter(@PathVariable String letterId, HttpServletRequest request) {
        //only santa can open letters
        String token = tokenService.getToken(request);
        LoginUser user = tokenService.getConnectedUser(token);

        if(Objects.equals(user.getRole(), "child")){
            return null;
        }

        RestTemplate restTemplate = new RestTemplate();
        String externalOpenUrl = databaseMicroserviceUrl + "/letters/open/" + letterId;

        try {
            ResponseEntity<String> response = restTemplate.postForEntity(externalOpenUrl, null, String.class);

            if (response.getStatusCode().is2xxSuccessful()) {
                return ResponseEntity.ok("Letter opened successfully.");
            } else {
                return ResponseEntity.status(500).body("Failed to open letter.");
            }
        } catch (Exception e) {
            return ResponseEntity.status(500).body("Error while opening letter.");
        }
    }

    @GetMapping("/wishlist/{appUserId}")
    public ResponseEntity<List<WishlistDto>> getUserWishlistByAppUserId(@PathVariable String appUserId, Model model, HttpServletRequest request) {
        String token = tokenService.getToken(request);
        LoginUser user = tokenService.getConnectedUser(token);

        if(Objects.equals(user.getRole(), "child") && user.getId()!= Integer.parseInt(appUserId)){
            return null;
        }

        RestTemplate restTemplate = new RestTemplate();

        String url = databaseMicroserviceUrl + "/wishlist/" + appUserId;

        ResponseEntity<List<WishlistDto>> response = restTemplate.exchange(
                url,
                HttpMethod.GET,
                null,
                new ParameterizedTypeReference<>() {
                }
        );

        List<WishlistDto> userWishlist = response.getBody();

        if (userWishlist != null) {
            userWishlist.forEach(System.out::println);
        }

        return ResponseEntity.ok().body(userWishlist);
    }

    @PostMapping("/wishlist")
    public ResponseEntity<String> createWishlistElement(
            @RequestBody CreateWishlistElementDto createWishlistElementDto,
            HttpServletRequest request) {
       //todo only post wishlist items to your whislist
        String token = tokenService.getToken(request);
        LoginUser user = tokenService.getConnectedUser(token);

        if(!user.getRole().equals("child")){
            return null;
        }

        RestTemplate restTemplate = new RestTemplate();
        String externalOpenUrl = databaseMicroserviceUrl + "/wishlist/" + user.getId();

        try {
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);

            HttpEntity<CreateWishlistElementDto> entity = new HttpEntity<>(createWishlistElementDto, headers);
            ResponseEntity<String> response = restTemplate.postForEntity(externalOpenUrl, entity, String.class);

            if (response.getStatusCode().is2xxSuccessful()) {
                return ResponseEntity.ok("Wishlist item successfully created.");
            } else {
                return ResponseEntity.status(500).body("Failed to create wishlist item.");
            }
        } catch (Exception e) {
            return ResponseEntity.status(500).body("Error while creating wish list item.");
        }
    }

    public WishlistDto getWishListItemById(String id){
        log.info("Retriving wish list item from DB service with id " + id);

        RestTemplate restTemplate = new RestTemplate();

        String url = databaseMicroserviceUrl + "/wishlist/item/" + id;

        ResponseEntity<WishlistDto> response = restTemplate.exchange(
                url,
                HttpMethod.GET,
                null,
                new ParameterizedTypeReference<>() {
                }
        );

       return response.getBody();
    }

    @DeleteMapping("/wishlist/{id}")
    public ResponseEntity<String> deleteWishlistElementById(@PathVariable String id, HttpServletRequest request) {

        String token = tokenService.getToken(request);
        LoginUser user = tokenService.getConnectedUser(token);

        WishlistDto wishlistDto = getWishListItemById(id);

        if(user == null ){
            return ResponseEntity.badRequest().body("User not found.");
        }
        if(wishlistDto == null){
            return ResponseEntity.badRequest().body("Item not found.");
        }
        if(Integer.parseInt(wishlistDto.getUserId()) != user.getId()){
            return ResponseEntity.badRequest().body("Permision denied.");
        }

        RestTemplate restTemplate = new RestTemplate();

        String url = databaseMicroserviceUrl + "/wishlist/" + id;

        return restTemplate.exchange(
                url,
                HttpMethod.DELETE,
                null,
                new ParameterizedTypeReference<>() {
                }
        );
    }

    @GetMapping("/")
    public String index() {
        return "index";
    }
    @GetMapping("/letters")
    public String letters() {
        return "letters";
    }
    @GetMapping("/login")
    public String login() {
        return "login";
    }
    @GetMapping("/register")
    public String register() {
        return "register";
    }
    @GetMapping("/home")
    public String home(){
        return "home";
    }
    @GetMapping("/home-admin")
    public String homeAdmin(){
        return "home-admin";
    }
    @GetMapping("/create-letter")
    public String createLetter(){
        return "create-letter";
    }
    @GetMapping("letters-admin")
    public String lettersAdmin(){
        return "letters-admin";
    }
    @GetMapping("users")
    public String users(){
        return "users";
    }
    @GetMapping("letters-user")
    public String lettersUser(){
        return "letters-user";
    }
    @GetMapping("/create-wishlist")
    public String createWishList(){
        return "create-wishlist";
    }
    @GetMapping("/see-wishlist")
    public String seeWishList(){
        return "see-wishlist";
    }
    @GetMapping("/wishlist-admin")
    public String wishlistAdmin(){
        return "wishlist-admin";
    }

}
