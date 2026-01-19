package ro.upb.business;

import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import ro.upb.business.dto.AppUserDto;
import ro.upb.business.dto.LoginDto;
import ro.upb.business.dto.LoginUser;
import ro.upb.business.dto.RegisterDto;

import java.util.List;

@Slf4j
@Service
public class TokenService {

    @Value("${myapp.authMicroserviceUrl}")
    public String authServiceURL ;

    public AppUserDto getUser(String appUserId) {
        RestTemplate restTemplate = new RestTemplate();

        String url = authServiceURL + "/users/name/" + appUserId;

        ResponseEntity<AppUserDto> response = restTemplate.exchange(
                url,
                HttpMethod.GET,
                null,
                new ParameterizedTypeReference<>() {
                }
        );

        AppUserDto appUsers = response.getBody();
        log.info("User with id : "+ appUserId + "found: " + appUsers.toString());
        return appUsers;
    }


    public String getToken(HttpServletRequest request) {
        String authorizationHeader = request.getHeader("Authorization");
        if (authorizationHeader != null && authorizationHeader.startsWith("Bearer ")) {
            return authorizationHeader.substring(7); // Extract token after "Bearer "
        }
        return "No token found!";
    }

    public String register(RegisterDto registerDto) {



        return "Failed to register!";
    }

    public String login(LoginDto loginDto) {
        RestTemplate restTemplate = new RestTemplate();

        String url = authServiceURL + "/token";

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON); // Set content type to JSON
        HttpEntity<LoginDto> requestEntity = new HttpEntity<>(loginDto, headers);

        ResponseEntity<String> response = restTemplate.exchange(
                url,
                HttpMethod.POST,
                requestEntity,
                new ParameterizedTypeReference<>() {
                }
        );

        if(response.getStatusCode() == HttpStatus.OK) {
            return (String) response.getBody();
        }

        return "Failed to login!";
    }

    public LoginUser getConnectedUser(String token) {
        RestTemplate restTemplate = new RestTemplate();

        String url = authServiceURL + "/users/me";

        HttpHeaders headers = new HttpHeaders();
        headers.set("Authorization", "Bearer " + token);

        // Create the request entity with the headers
        HttpEntity<Void> entity = new HttpEntity<>(headers);


        ResponseEntity<LoginUser> response = restTemplate.exchange(
                url,
                HttpMethod.GET,
                entity,
                new ParameterizedTypeReference<>() {
                }
        );

        LoginUser appUsers = response.getBody();

        return appUsers;
    }

}
