import org.junit.Test;
import static org.junit.Assert.*;
import java.util.List;

public class FileHandlerTest {
    
    @Test
    public void testUserAuthenticationValid() {
        // This test assumes you have test data in your files
        User user = FileHandler.authenticate("admin", "Admin123!");
        assertNotNull("Valid admin should authenticate", user);
        assertEquals("admin", user.getRole());
    }
    
    @Test
    public void testUserAuthenticationInvalid() {
        User user = FileHandler.authenticate("nonexistent", "wrongpass");
        assertNull("Invalid credentials should return null", user);
    }
    
    @Test
    public void testLoadLands() {
        List<Land> lands = FileHandler.loadLands();
        assertNotNull("Loaded lands should not be null", lands);
        // If you have sample data, you can add more assertions
    }
    
    @Test
    public void testSearchLands() {
        SearchCriteria criteria = new SearchCriteria();
        criteria.setRegion("Ramallah");
        criteria.setPurpose("residential");
        
        List<Land> results = FileHandler.searchLands(criteria);
        assertNotNull("Search results should not be null", results);
    }
    
    @Test
    public void testIsUsernameAvailable() {
        boolean available = FileHandler.isUsernameAvailable("completelynewuser123");
        assertTrue("New username should be available", available);
    }
}