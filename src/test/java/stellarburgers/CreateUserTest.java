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

public class CreateUserTest {

    private UserClient userClient;
    private User user;
    private String accessToken;

    @Before
    public void setUp() {
        userClient = new UserClient();
        user = UserGenerator.getRandomUser();
    }

    @After
    public void tearDown() {
        if (accessToken != null) {
            userClient.delete(accessToken);
        }
    }

    @Test
    @DisplayName("Создание уникального пользователя")
    @Description("Проверка, что можно создать уникального пользователя и получить код 200")
    public void createUniqueUserReturnsSuccess() {
        ValidatableResponse response = userClient.create(user);
        checkSuccessCreate(response);
        accessToken = response.extract().path("accessToken");
    }

    @Test
    @DisplayName("Создание пользователя, который уже зарегистрирован")
    @Description("Проверка, что при повторной регистрации возвращается 403 и сообщение об ошибке")
    public void createDuplicateUserReturnsForbidden() {
        accessToken = userClient.create(user)
                .extract().path("accessToken");

        ValidatableResponse response = userClient.create(user);
        checkDuplicateUserError(response);
    }

    @Test
    @DisplayName("Создание пользователя без email")
    @Description("Проверка, что без обязательного поля email возвращается 403")
    public void createUserWithoutEmailReturnsForbidden() {
        user.setEmail(null);
        ValidatableResponse response = userClient.create(user);
        checkMissingFieldError(response);
    }

    @Test
    @DisplayName("Создание пользователя без пароля")
    @Description("Проверка, что без обязательного поля password возвращается 403")
    public void createUserWithoutPasswordReturnsForbidden() {
        user.setPassword(null);
        ValidatableResponse response = userClient.create(user);
        checkMissingFieldError(response);
    }

    @Test
    @DisplayName("Создание пользователя без имени")
    @Description("Проверка, что без обязательного поля name возвращается 403")
    public void createUserWithoutNameReturnsForbidden() {
        user.setName(null);
        ValidatableResponse response = userClient.create(user);
        checkMissingFieldError(response);
    }

    @Step("Проверка успешного создания пользователя")
    private void checkSuccessCreate(ValidatableResponse response) {
        response.statusCode(200)
                .body("success", is(true));
    }

    @Step("Проверка ошибки при создании дубликата пользователя")
    private void checkDuplicateUserError(ValidatableResponse response) {
        response.statusCode(403)
                .body("success", is(false))
                .body("message", equalTo("User already exists"));
    }

    @Step("Проверка ошибки при отсутствии обязательного поля")
    private void checkMissingFieldError(ValidatableResponse response) {
        response.statusCode(403)
                .body("success", is(false))
                .body("message", equalTo("Email, password and name are required fields"));
    }
}
