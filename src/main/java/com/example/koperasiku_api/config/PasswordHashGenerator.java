
package com.example.koperasiku_api.config;

import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

public class PasswordHashGenerator {

    public static void main(String[] args) {

        BCryptPasswordEncoder encoder =
                new BCryptPasswordEncoder();

        String password = "PASSWORD_BARU";

        String hash = encoder.encode(password);
    }
}
