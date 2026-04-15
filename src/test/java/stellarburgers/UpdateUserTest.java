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

import java.util.UUID;

import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.is;

public class UpdateUserTest {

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
    @DisplayName("Изменение email с авторизацией")
    @Description("Проверка, что авторизованный пользователь может изменить email")
    public void updateEmailWithAuthReturnsSuccess() {
        String newEmail = UUID.randomUUID().toString().substring(0, 8) + "@yandex.ru";
        User updatedUser = new User();
        updatedUser.setEmail(newEmail);

        ValidatableResponse response = userClient.update(updatedUser, accessToken);
        checkSuccessUpdateWithEmail(response, newEmail.toLowerCase());
    }

    @Test
    @DisplayName("Изменение имени с авторизацией")
    @Description("Проверка, что авторизованный пользователь может изменить имя")
    public void updateNameWithAuthReturnsSuccess() {
        String newName = "NewName" + UUID.randomUUID().toString().substring(0, 5);
        User updatedUser = new User();
        updatedUser.setName(newName);

        ValidatableResponse response = userClient.update(updatedUser, accessToken);
        checkSuccessUpdateWithName(response, newName);
    }

    @Test
    @DisplayName("Изменение пароля с авторизацией")
    @Description("Проверка, что авторизованный пользователь может изменить пароль")
    public void updatePasswordWithAuthReturnsSuccess() {
        User updatedUser = new User();
        updatedUser.setPassword("newpassword123");

        ValidatableResponse response = userClient.update(updatedUser, accessToken);
        checkSuccessUpdate(response);
    }

    @Test
    @DisplayName("Изменение email без авторизации")
    @Description("Проверка, что без авторизации изменение email возвращает 401")
    public void updateEmailWithoutAuthReturnsUnauthorized() {
        User updatedUser = new User();
        updatedUser.setEmail("new@yandex.ru");

        ValidatableResponse response = userClient.updateWithoutAuth(updatedUser);
        checkUnauthorizedError(response);
    }

    @Test
    @DisplayName("Изменение имени без авторизации")
    @Description("Проверка, что без авторизации изменение имени возвращает 401")
    public void updateNameWithoutAuthReturnsUnauthorized() {
        User updatedUser = new User();
        updatedUser.setName("NewName");

        ValidatableResponse response = userClient.updateWithoutAuth(updatedUser);
        checkUnauthorizedError(response);
    }

    @Test
    @DisplayName("Изменение пароля без авторизации")
    @Description("Проверка, что без авторизации изменение пароля возвращает 401")
    public void updatePasswordWithoutAuthReturnsUnauthorized() {
        User updatedUser = new User();
        updatedUser.setPassword("newpassword");

        ValidatableResponse response = userClient.updateWithoutAuth(updatedUser);
        checkUnauthorizedError(response);
    }

    @Step("Проверка успешного обновления данных пользователя")
    private void checkSuccessUpdate(ValidatableResponse response) {
        response.statusCode(200)
                .body("success", is(true));
    }

    @Step("Проверка успешного обновления email")
    private void checkSuccessUpdateWithEmail(ValidatableResponse response, String expectedEmail) {
        response.statusCode(200)
                .body("success", is(true))
                .body("user.email", equalTo(expectedEmail));
    }

    @Step("Проверка успешного обновления имени")
    private void checkSuccessUpdateWithName(ValidatableResponse response, String expectedName) {
        response.statusCode(200)
                .body("success", is(true))
                .body("user.name", equalTo(expectedName));
    }

    @Step("Проверка ошибки авторизации при обновлении данных")
    private void checkUnauthorizedError(ValidatableResponse response) {
        response.statusCode(401)
                .body("success", is(false))
                .body("message", equalTo("You should be authorised"));
    }
}
