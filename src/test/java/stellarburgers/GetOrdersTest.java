package stellarburgers;

import io.qameta.allure.Description;
import io.qameta.allure.Step;
import io.qameta.allure.junit4.DisplayName;
import io.restassured.response.ValidatableResponse;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import stellarburgers.client.OrderClient;
import stellarburgers.client.UserClient;
import stellarburgers.client.UserGenerator;
import stellarburgers.model.Order;
import stellarburgers.model.User;

import java.util.Collections;
import java.util.List;

import static org.hamcrest.Matchers.*;

public class GetOrdersTest {

    private UserClient userClient;
    private OrderClient orderClient;
    private User user;
    private String accessToken;

    @Before
    public void setUp() {
        userClient = new UserClient();
        orderClient = new OrderClient();
        user = UserGenerator.getRandomUser();
        accessToken = userClient.create(user)
                .extract().path("accessToken");

        List<String> ingredientIds = orderClient.getIngredients()
                .extract().path("data._id");
        Order order = new Order(Collections.singletonList(ingredientIds.get(0)));
        orderClient.createWithAuth(order, accessToken);
    }

    @After
    public void tearDown() {
        if (accessToken != null) {
            userClient.delete(accessToken);
        }
    }

    @Test
    @DisplayName("Получение заказов авторизованного пользователя")
    @Description("Проверка, что авторизованный пользователь может получить свои заказы")
    public void getOrdersWithAuthReturnsSuccess() {
        ValidatableResponse response = orderClient.getOrdersWithAuth(accessToken);
        checkSuccessGetOrders(response);
    }

    @Test
    @DisplayName("Получение заказов без авторизации")
    @Description("Проверка, что без авторизации получение заказов возвращает 401")
    public void getOrdersWithoutAuthReturnsUnauthorized() {
        ValidatableResponse response = orderClient.getOrdersWithoutAuth();
        checkUnauthorizedError(response);
    }

    @Step("Проверка успешного получения заказов")
    private void checkSuccessGetOrders(ValidatableResponse response) {
        response.statusCode(200)
                .body("success", is(true))
                .body("orders", notNullValue())
                .body("orders.size()", greaterThan(0));
    }

    @Step("Проверка ошибки авторизации при получении заказов")
    private void checkUnauthorizedError(ValidatableResponse response) {
        response.statusCode(401)
                .body("success", is(false))
                .body("message", equalTo("You should be authorised"));
    }
}
