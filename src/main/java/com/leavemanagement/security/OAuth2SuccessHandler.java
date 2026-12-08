package com.leavemanagement.security;

import com.leavemanagement.enums.UserRole;
import com.leavemanagement.model.User;
import com.leavemanagement.repository.UserRepository;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.security.web.authentication.SimpleUrlAuthenticationSuccessHandler;
import org.springframework.stereotype.Component;

import java.io.IOException;

@Component
public class OAuth2SuccessHandler extends SimpleUrlAuthenticationSuccessHandler {

    @Autowired
    private UserRepository userRepository;

    @Override
    public void onAuthenticationSuccess(HttpServletRequest request, HttpServletResponse response, Authentication authentication)
            throws IOException, ServletException {

        OAuth2User oauthUser = (OAuth2User) authentication.getPrincipal();
        String email = oauthUser.getAttribute("email");
        String givenName = oauthUser.getAttribute("given_name");
        String familyName = oauthUser.getAttribute("family_name");

        if (email != null) {
            email = email.toLowerCase().trim();
            User user = userRepository.findByEmail(email).orElse(null);

            if (user == null) {
                // Brand new Google user
                user = new User(
                        givenName != null ? givenName : "GoogleUser",
                        familyName != null ? familyName : "",
                        email,
                        "", // Empty password for social login
                        "Software Engineer",
                        "Engineering",
                        UserRole.EMPLOYEE
                );
                userRepository.save(user);
                // Redirect to frontend with setup query parameter
                setDefaultTargetUrl("/index.html?setup=true");
            } else if (user.getProfession() == null || user.getProfession().isEmpty() || user.getDepartment() == null) {
                setDefaultTargetUrl("/index.html?setup=true");
            } else {
                setDefaultTargetUrl("/index.html");
            }
        } else {
            setDefaultTargetUrl("/index.html");
        }

        super.onAuthenticationSuccess(request, response, authentication);
    }
}