package usersservice.entity;

import jakarta.persistence.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "users")
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    public Long id;

    @Column(unique = true, nullable = false)
    public String username;

    @Column(nullable = false)
    public String password;

    public String email;

    public String role;

    public boolean enabled = true;

    @Column(name = "created_at")
    public LocalDateTime createdAt = LocalDateTime.now();

    public User() {}

}
