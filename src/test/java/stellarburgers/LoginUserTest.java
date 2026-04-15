package stellarburgers;

import io.qameta.allure.Description;
import io.qameta.allure.Step;
import io.qameta.allure.junit4.DisplayName;
import io.restassured.response.ValidatableResponse;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import stellarburgers.client.UserClient;
import stellarburgers.client.UserGenerator;
import stellarburgers.model.User;

import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.is;
import static org.hamcrest.Matchers.notNullValue;

public class LoginUserTest {

    private UserClient userClient;
    private User user;
    private String accessToken;

    @Before
    public void setUp() {
        userClient = new UserClient();
        user = UserGenerator.getRandomUser();
        accessToken = userClient.create(user)
                .extract().path("accessToken");
    }

    @After
    public void tearDown() {
        if (accessToken != null) {
            userClient.delete(accessToken);
        }
    }

    @Test
    @DisplayName("Логин под существующим пользователем")
    @Description("Проверка успешного логина с корректными данными")
    public void loginWithValidCredentialsReturnsSuccess() {
        ValidatableResponse response = userClient.login(user);
        checkSuccessLogin(response);
    }

    @Test
    @DisplayName("Логин с неверным email")
    @Description("Проверка, что при неверном email возвращается 401")
    public void loginWithWrongEmailReturnsUnauthorized() {
        User wrongUser = new User("wrong@yandex.ru", user.getPassword(), user.getName());
        ValidatableResponse response = userClient.login(wrongUser);
        checkLoginError(response);
    }

    @Test
    @DisplayName("Логин с неверным паролем")
    @Description("Проверка, что при неверном пароле возвращается 401")
    public void loginWithWrongPasswordReturnsUnauthorized() {
        User wrongUser = new User(user.getEmail(), "wrongpassword", user.getName());
        ValidatableResponse response = userClient.login(wrongUser);
        checkLoginError(response);
    }

    @Step("Проверка успешного логина")
    private void checkSuccessLogin(ValidatableResponse response) {
        response.statusCode(200)
                .body("success", is(true))
                .body("accessToken", notNullValue())
                .body("refreshToken", notNullValue());
    }

    @Step("Проверка ошибки логина с неверными данными")
    private void checkLoginError(ValidatableResponse response) {
        response.statusCode(401)
                .body("success", is(false))
                .body("message", equalTo("email or password are incorrect"));
    }
}
