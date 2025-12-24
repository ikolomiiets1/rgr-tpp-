package org.example.config;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.util.Base64;

@Component
public class CustomPasswordEncoder implements PasswordEncoder {
    @Override
    public String encode(CharSequence rawPassword) {
        return Base64.getEncoder().encodeToString(rawPassword.toString().getBytes());
    }

    @Override
    public boolean matches(CharSequence rawPassword, String encodedPassword) {
        try{
            String decodedPassword = new String(Base64.getDecoder().decode(encodedPassword));
            return rawPassword.toString().equals(decodedPassword);
        } catch (Exception e) {
            return false;
        }
    }
}
