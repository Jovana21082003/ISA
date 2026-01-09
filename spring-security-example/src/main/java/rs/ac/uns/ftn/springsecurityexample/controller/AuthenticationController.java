package rs.ac.uns.ftn.springsecurityexample.controller;

import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.util.UriComponentsBuilder;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import rs.ac.uns.ftn.springsecurityexample.dto.JwtAuthenticationRequest;
import rs.ac.uns.ftn.springsecurityexample.dto.UserRequest;
import rs.ac.uns.ftn.springsecurityexample.dto.UserTokenState;
import rs.ac.uns.ftn.springsecurityexample.exception.ResourceConflictException;
import rs.ac.uns.ftn.springsecurityexample.model.User;
import rs.ac.uns.ftn.springsecurityexample.model.VerificationToken;
import rs.ac.uns.ftn.springsecurityexample.service.UserService;
import rs.ac.uns.ftn.springsecurityexample.util.TokenUtils;
import rs.ac.uns.ftn.springsecurityexample.repository.VerificationTokenRepository;
import rs.ac.uns.ftn.springsecurityexample.service.EmailService;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Map;
import java.util.UUID;


//Kontroler zaduzen za autentifikaciju korisnika
@RestController
@RequestMapping(value = "/auth", produces = MediaType.APPLICATION_JSON_VALUE)
public class AuthenticationController {

	@Autowired
	private TokenUtils tokenUtils;

	@Autowired
	private AuthenticationManager authenticationManager;

	@Autowired
	private UserService userService;
	private final VerificationTokenRepository tokenRepository;
	private final EmailService emailService;
	// Prvi endpoint koji pogadja korisnik kada se loguje.
	// Tada zna samo svoje korisnicko ime i lozinku i to prosledjuje na backend.

	public AuthenticationController(UserService userService, VerificationTokenRepository tokenRepository, EmailService emailService) {
		this.userService = userService;
		this.tokenRepository = tokenRepository;
		this.emailService = emailService;
	}
	@PostMapping("/login")
	public ResponseEntity<UserTokenState> createAuthenticationToken(
			@RequestBody JwtAuthenticationRequest authenticationRequest, HttpServletResponse response) {
		// Ukoliko kredencijali nisu ispravni, logovanje nece biti uspesno, desice se
		// AuthenticationException
		Authentication authentication = authenticationManager.authenticate(new UsernamePasswordAuthenticationToken(
				authenticationRequest.getEmail(), authenticationRequest.getPassword()));

		// Ukoliko je autentifikacija uspesna, ubaci korisnika u trenutni security
		// kontekst
		SecurityContextHolder.getContext().setAuthentication(authentication);

		// Kreiraj token za tog korisnika
		User user = (User) authentication.getPrincipal();
		String jwt = tokenUtils.generateToken(user.getEmail());
		int expiresIn = tokenUtils.getExpiredIn();

		// Vrati token kao odgovor na uspesnu autentifikaciju
		return ResponseEntity.ok(new UserTokenState(jwt, expiresIn));
	}

	// Endpoint za registraciju novog korisnika
	@PostMapping("/signup")
	public ResponseEntity<User> addUser(@Valid @RequestBody UserRequest userRequest, UriComponentsBuilder ucBuilder) {

		if (!userRequest.getPassword().equals(userRequest.getConfirmPassword())) {
			throw new IllegalArgumentException("Passwords do not match.");
		}
		User existUser = this.userService.findByEmail(userRequest.getEmail());

		if (existUser != null) {
			throw new ResourceConflictException(userRequest.getId(), "Email already exists");
		}

		User existByUsername = this.userService.findByUsername(userRequest.getUsername());
		if (existByUsername != null) {
			throw new ResourceConflictException(userRequest.getId(), "Username already exists");
		}

		User user = this.userService.save(userRequest);

		String token = UUID.randomUUID().toString();
		VerificationToken vt = new VerificationToken();
		vt.setToken(token);
		vt.setUser(user);
		vt.setExpiresAt(Instant.now().plus(24, ChronoUnit.HOURS));
		tokenRepository.save(vt);

		String link = "http://localhost:8082/auth/activate?token=" + token;
		emailService.sendActivationEmail(user.getEmail(), user.getFirstName(), link);

		return new ResponseEntity<>(user, HttpStatus.CREATED);
	}


	@GetMapping("/activate")
	public ResponseEntity<?> activate(@RequestParam String token) {
		VerificationToken vt = tokenRepository.findByToken(token)
				.orElseThrow(() -> new IllegalArgumentException("Invalid activation token."));

		if (vt.isExpired()) {
			throw new IllegalArgumentException("Activation token expired.");
		}
		if (vt.isUsed()) {
			throw new IllegalArgumentException("Activation token already used.");
		}

		User user = vt.getUser();
		user.setEnabled(true);
		userService.saveUser(user);

		vt.setUsed(true);
		tokenRepository.save(vt);

		return ResponseEntity.ok(Map.of("message", "Account activated successfully."));
	}

}