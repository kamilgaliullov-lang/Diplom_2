package stellarburgers.client;

import stellarburgers.model.User;

import java.util.UUID;

public class UserGenerator {

    public static User getRandomUser() {
        String unique = UUID.randomUUID().toString().substring(0, 8);
        return new User(
                unique + "@yandex.ru",
                "password123",
                "TestUser" + unique
        );
    }
}
