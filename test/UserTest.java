import org.junit.Before;
import org.junit.Test;
import static org.junit.Assert.*;

public class UserTest {
    
    private User user;
    
    @Before
    public void setUp() {
        user = new User("U1", "testuser", "password123", "user@test.com", "user");
    }
    
    @Test
    public void testUserCreation() {
        assertEquals("U1", user.getId());
        assertEquals("testuser", user.getUsername());
        assertEquals("password123", user.getPassword());
        assertEquals("user@test.com", user.getEmail());
        assertEquals("user", user.getRole());
    }
    
    @Test
    public void testDefaultPreferences() {
        assertEquals("SHEKEL", user.getPreferredCurrency());
        assertEquals("All", user.getPreferredRegion());
    }
    
    @Test
    public void testSetters() {
        user.setPreferredRegion("Ramallah");
        user.setPreferredCurrency("DOLLAR");
        
        assertEquals("Ramallah", user.getPreferredRegion());
        assertEquals("DOLLAR", user.getPreferredCurrency());
    }
    
    @Test
    public void testToString() {
        String result = user.toString();
        assertTrue(result.contains("U1"));
        assertTrue(result.contains("testuser"));
        assertTrue(result.contains("user@test.com"));
    }
    
    @Test
    public void testFromString() {
        String userData = "U2,admin,admin123,admin@test.com,admin,Ramallah,DOLLAR";
        User adminUser = User.fromString(userData);
        
        assertNotNull(adminUser);
        assertEquals("U2", adminUser.getId());
        assertEquals("admin", adminUser.getUsername());
        assertEquals("Ramallah", adminUser.getPreferredRegion());
        assertEquals("DOLLAR", adminUser.getPreferredCurrency());
    }
}