package swap.sewingbee.web.form;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/** Registration input; validated at the boundary and re-rendered with typed values. */
public class RegisterForm {

    @NotBlank(message = "Tell the circle what to call you")
    @Size(max = 80, message = "Keep your name under 80 characters")
    @Pattern(regexp = "^[\\p{L}0-9 .'\\-]*$", message = "Letters, numbers, spaces, apostrophes and hyphens only")
    private String displayName = "";

    @NotBlank(message = "An email address is needed to sign in")
    @Email(message = "That does not look like an email address")
    @Size(max = 254, message = "That email address is too long")
    private String email = "";

    @Size(max = 80, message = "Keep your city under 80 characters")
    private String city = "";

    @NotBlank(message = "Choose a password")
    @Size(min = 8, max = 72, message = "Use at least 8 characters")
    private String password = "";

    @NotBlank(message = "Repeat your password")
    private String confirmPassword = "";

    public boolean passwordsMatch() {
        return password != null && password.equals(confirmPassword);
    }

    public String getDisplayName() {
        return displayName;
    }

    public void setDisplayName(String displayName) {
        this.displayName = displayName;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getCity() {
        return city;
    }

    public void setCity(String city) {
        this.city = city;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public String getConfirmPassword() {
        return confirmPassword;
    }

    public void setConfirmPassword(String confirmPassword) {
        this.confirmPassword = confirmPassword;
    }
}
