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

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.hamcrest.Matchers.*;

public class CreateOrderTest {

    private UserClient userClient;
    private OrderClient orderClient;
    private User user;
    private String accessToken;
    private List<String> ingredientIds;

    @Before
    public void setUp() {
        userClient = new UserClient();
        orderClient = new OrderClient();
        user = UserGenerator.getRandomUser();
        accessToken = userClient.create(user)
                .extract().path("accessToken");

        ingredientIds = orderClient.getIngredients()
                .extract().path("data._id");
    }

    @After
    public void tearDown() {
        if (accessToken != null) {
            userClient.delete(accessToken);
        }
    }

    @Test
    @DisplayName("Создание заказа с авторизацией и ингредиентами")
    @Description("Проверка, что авторизованный пользователь может создать заказ с ингредиентами")
    public void createOrderWithAuthAndIngredientsReturnsSuccess() {
        Order order = new Order(Arrays.asList(ingredientIds.get(0), ingredientIds.get(1)));
        ValidatableResponse response = orderClient.createWithAuth(order, accessToken);
        checkSuccessOrderCreation(response);
    }

    @Test
    @DisplayName("Создание заказа без авторизации с ингредиентами")
    @Description("Проверка, что неавторизованный пользователь может создать заказ с ингредиентами")
    public void createOrderWithoutAuthReturnsSuccess() {
        Order order = new Order(Arrays.asList(ingredientIds.get(0), ingredientIds.get(1)));
        ValidatableResponse response = orderClient.createWithoutAuth(order);
        checkSuccessOrderCreationWithoutAuth(response);
    }

    @Test
    @DisplayName("Создание заказа без ингредиентов")
    @Description("Проверка, что создание заказа без ингредиентов возвращает 400")
    public void createOrderWithoutIngredientsReturnsBadRequest() {
        Order order = new Order(Collections.emptyList());
        ValidatableResponse response = orderClient.createWithAuth(order, accessToken);
        checkNoIngredientsError(response);
    }

    @Test
    @DisplayName("Создание заказа с неверным хешем ингредиента")
    @Description("Проверка, что при неверном хеше ингредиента возвращается 500")
    public void createOrderWithInvalidIngredientHashReturnsError() {
        Order order = new Order(Collections.singletonList("invalidhash123"));
        ValidatableResponse response = orderClient.createWithAuth(order, accessToken);
        checkInvalidHashError(response);
    }

    @Step("Проверка успешного создания заказа с авторизацией")
    private void checkSuccessOrderCreation(ValidatableResponse response) {
        response.statusCode(200)
                .body("success", is(true))
                .body("order.number", notNullValue());
    }

    @Step("Проверка успешного создания заказа без авторизации")
    private void checkSuccessOrderCreationWithoutAuth(ValidatableResponse response) {
        response.statusCode(200)
                .body("success", is(true));
    }

    @Step("Проверка ошибки при создании заказа без ингредиентов")
    private void checkNoIngredientsError(ValidatableResponse response) {
        response.statusCode(400)
                .body("success", is(false))
                .body("message", equalTo("Ingredient ids must be provided"));
    }

    @Step("Проверка ошибки при создании заказа с невалидным хешем")
    private void checkInvalidHashError(ValidatableResponse response) {
        response.statusCode(500);
    }
}
