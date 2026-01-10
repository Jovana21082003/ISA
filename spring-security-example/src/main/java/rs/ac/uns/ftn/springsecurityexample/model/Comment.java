package rs.ac.uns.ftn.springsecurityexample.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "comments")
public class Comment {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 1000)
    private String text;

    @Column(nullable = false)
    private LocalDateTime createdAt;

    @ManyToOne
    @JoinColumn(name="user_id", nullable = false)
    private User user;

    @ManyToOne
    @JoinColumn(name = "post_id", nullable = false)
    private Post post;

    public Comment(){
        this.createdAt = LocalDateTime.now();
    }

    public Comment(String text, User user, Post post){
        this.text = text;
        this.user= user;
        this.post = post;
        this.createdAt = LocalDateTime.now();
    }

    public Long getId(){return id;}
    public String getText() {return text;}
    public LocalDateTime getCreatedAt() {return createdAt;}
    public User getUser() {return user;}
    public Post getPost() {return post;}
}
