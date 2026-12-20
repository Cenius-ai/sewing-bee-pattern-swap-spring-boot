package swap.sewingbee.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.Instant;

/** A member of the swap circle. "user" is reserved in H2, hence app_user. */
@Entity
@Table(name = "app_user")
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 254)
    private String email;

    @Column(nullable = false, length = 80)
    private String displayName;

    @Column(nullable = false, length = 100)
    private String passwordHash;

    @Column(length = 80)
    private String city;

    @Column(nullable = false, length = 20)
    private String role = "MEMBER";

    @Column(nullable = false)
    private Instant joinedAt = Instant.now();

    protected User() {
    }

    public User(String email, String displayName, String passwordHash, String city) {
        this.email = email;
        this.displayName = displayName;
        this.passwordHash = passwordHash;
        this.city = city;
        this.joinedAt = Instant.now();
    }

    public Long getId() {
        return id;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getDisplayName() {
        return displayName;
    }

    public void setDisplayName(String displayName) {
        this.displayName = displayName;
    }

    public String getPasswordHash() {
        return passwordHash;
    }

    public void setPasswordHash(String passwordHash) {
        this.passwordHash = passwordHash;
    }

    public String getCity() {
        return city;
    }

    public void setCity(String city) {
        this.city = city;
    }

    public String getRole() {
        return role;
    }

    public Instant getJoinedAt() {
        return joinedAt;
    }

    public void setJoinedAt(Instant joinedAt) {
        this.joinedAt = joinedAt;
    }

    /** First letter of the display name, used for the avatar chip. */
    public String getInitial() {
        return displayName == null || displayName.isBlank()
                ? "?"
                : displayName.substring(0, 1).toUpperCase();
    }
}
