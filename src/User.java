import java.io.Serializable;

public class User implements Serializable {
    private static final long serialVersionUID = 1L;
    
    private String id;
    private String username;
    private String password;
    private String email;
    private String role;
    private String preferredRegion;
    private String preferredCurrency;

    public User(String id, String username, String password, String email, String role) {
        this.id = id;
        this.username = username;
        this.password = password;
        this.email = email;
        this.role = role;
        this.preferredCurrency = "SHEKEL";
        this.preferredRegion = "All";
    }

    public String getId() { return id; }
    public String getUsername() { return username; }
    public String getPassword() { return password; }
    public String getEmail() { return email; }
    public String getRole() { return role; }
    public String getPreferredRegion() { return preferredRegion; }
    public String getPreferredCurrency() { return preferredCurrency; }
    
    public void setPreferredRegion(String region) { this.preferredRegion = region; }
    public void setPreferredCurrency(String currency) { this.preferredCurrency = currency; }

    public String toString() {
        return id + "," + username + "," + password + "," + email + "," + role + "," + 
               preferredRegion + "," + preferredCurrency;
    }

    public static User fromString(String data) {
        String[] parts = data.split(",");
        if (parts.length >= 5) {
            User user = new User(parts[0], parts[1], parts[2], parts[3], parts[4]);
            if (parts.length > 5) user.setPreferredRegion(parts[5]);
            if (parts.length > 6) user.setPreferredCurrency(parts[6]);
            return user;
        }
        return null;
    }
}