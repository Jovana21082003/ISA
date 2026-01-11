package rs.ac.uns.ftn.springsecurityexample.dto;

import rs.ac.uns. ftn.springsecurityexample. model.User;

public class UserPublicDto {
    private final Long id;
    private final String username;
    private final String firstName;
    private final String lastName;

    public UserPublicDto(User user) {
        this. id = user.getId();
        this.username = user.getUsername();
        this.firstName = user. getFirstName();
        this.lastName = user.getLastName();
    }

    // Getters
    public Long getId() { return id; }
    public String getUsername() { return username; }
    public String getFirstName() { return firstName; }
    public String getLastName() { return lastName; }
}