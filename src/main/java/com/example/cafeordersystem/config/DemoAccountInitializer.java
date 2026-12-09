package com.example.cafeordersystem.config;

import org.springframework.boot.CommandLineRunner;
import org.springframework.core.env.Environment;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import org.springframework.security.crypto.password.PasswordEncoder;

import com.example.cafeordersystem.entity.User;
import com.example.cafeordersystem.repository.UserRepository;

@Component
public class DemoAccountInitializer implements CommandLineRunner {

	private final SecurityFilterChain securityFilterChain;

	private final UserRepository userRepository;

	private final PasswordEncoder passwordEncoder;

	private final Environment environment;

	public DemoAccountInitializer(UserRepository userRepository, PasswordEncoder passwordEncoder,
			Environment environment, SecurityFilterChain securityFilterChain) {
		this.userRepository = userRepository;
		this.passwordEncoder = passwordEncoder;
		this.environment = environment;
		this.securityFilterChain = securityFilterChain;
	}

	@Override
	@Transactional
	public void run(String... args) {

		activateDemoAccount(
				"testcustomer",
				"CAFE_CUSTOMER_PASSWORD");

		activateDemoAccount(
				"testadmin",
				"CAFE_ADMIN_PASSWORD");
	}

	private void activateDemoAccount(String username, String environmentName) {
		String password = environment.getProperty(environmentName);
		if (password == null || password.isBlank()) {
			return;
		}

		User user = userRepository
				.findByUsername(username)
				.orElseThrow(() -> new IllegalStateException(
						"学習用ユーザーが存在しません: " + username));

		if (user.isEnabled()) {

			return;
		}

		String passwordHash = passwordEncoder.encode(password);

		user.activateWithPasswordHash(passwordHash);

		userRepository.save(user);
	}
}
