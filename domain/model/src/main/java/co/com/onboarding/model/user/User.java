package co.com.onboarding.model.user;
import lombok.Builder;
import lombok.Data;

@Data
@Builder(toBuilder = true)
public class User {
    private String id;
    private String email;
    private String firstName;
    private String lastName;
    private String avatar;
}
