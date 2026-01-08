package steps;

import config.RestConfig;
import io.qameta.allure.Step;
import io.restassured.http.ContentType;
import io.restassured.response.Response;
import models.Order;
import models.User;

import static io.restassured.RestAssured.given;

public class OrderSteps {

    public static final String ORDERS_HANDLER = "/api/orders";

    @Step("Создание заказа")
    public Response createOrder(Order order, User user){
            return given()
                    .header("Authorization",user.getAccessToken())
                    .baseUri(RestConfig.MAIN_BURGER_URI)
                    .contentType(ContentType.JSON)
                    .body(order)
                    .when()
                    .post(ORDERS_HANDLER);

    }

    @Step("Попытка создания заказа без авторизации")
    public Response createUnauthorizedOrder(Order order){
        return given()
                .baseUri(RestConfig.MAIN_BURGER_URI)
                .contentType(ContentType.JSON)
                .body(order)
                .when()
                .post(ORDERS_HANDLER);
    }
}

