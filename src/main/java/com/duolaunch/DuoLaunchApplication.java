package com.duolaunch;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.security.autoconfigure.UserDetailsServiceAutoConfiguration;

// Accounts come from our own table, so Spring must not create its default user.
@SpringBootApplication(exclude = UserDetailsServiceAutoConfiguration.class)
public class DuoLaunchApplication {

	public static void main(String[] args) {
		SpringApplication.run(DuoLaunchApplication.class, args);
	}

}
