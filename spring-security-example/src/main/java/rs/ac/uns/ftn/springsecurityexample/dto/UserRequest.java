package rs.ac.uns.ftn.springsecurityexample.dto;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import jakarta.validation.constraints.Pattern;

// DTO koji preuzima podatke iz HTML forme za registraciju
public class UserRequest {

	private Long id;

	@NotBlank(message = "Username is required.")
	@Size(min = 3, max = 30, message = "Username must be between 3 and 30 characters.")
	private String username;

	@NotBlank(message = "Password is required.")
	@Size(min = 8, max = 30, message = "Password must be between 8 and 30 characters.")
	@Pattern(
			regexp = "^(?=.*[a-z])(?=.*[A-Z])(?=.*\\d)(?=.*[@$!%*?&])[A-Za-z\\d@$!%*?&]{8,}$",
			message = "Password must contain at least one uppercase letter, one lowercase letter, one number, and one special character."
	)
	private String password;

	@NotBlank(message = "Confirm password is required.")
	private String confirmPassword;


	@NotBlank(message = "Address is required.")
	private String address;

	@NotBlank(message = "First name is required.")
	@Size(min = 2, max = 30, message = "First name must be between 2 and 30 characters.")
	private String firstname;

	@NotBlank(message = "Last name is required.")
	@Size(min = 2, max = 30, message = "Last name must be between 2 and 30 characters.")
	private String lastname;

	@NotBlank(message = "Email is required.")
	@Email(message = "Email format is invalid.")
	@Pattern(
			regexp = "^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$",
			message = "Email must be in a valid format (e.g. name@example.com)."
	)
	private String email;

	public String getUsername() {
		return username;
	}

	public void setUsername(String username) {
		this.username = username;
	}

	public String getConfirmPassword() {
		return confirmPassword;
	}

	public void setConfirmPassword(String confirmPassword) {
		this.confirmPassword = confirmPassword;
	}

	public String getPassword() {
		return password;
	}

	public void setPassword(String password) {
		this.password = password;
	}

	public String getFirstname() {
		return firstname;
	}

	public void setFirstname(String firstname) {
		this.firstname = firstname;
	}

	public String getLastname() {
		return lastname;
	}

	public void setLastname(String lastname) {
		this.lastname = lastname;
	}

	public Long getId() {
		return id;
	}

	public void setId(Long id) {
		this.id = id;
	}

	public String getEmail() {
		return email;
	}

	public void setEmail(String email) {
		this.email = email;
	}

	public String getAddress() {
		return address;
	}

	public void setAddress(String address) {
		this.address = address;
	}

}
