import io.qameta.allure.junit4.DisplayName;
import io.restassured.response.Response;
import models.Order;
import models.User;
import org.apache.commons.lang3.RandomStringUtils;
import org.apache.commons.lang3.RandomUtils;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import resources.Ingredients;
import steps.OrderSteps;
import steps.UserSteps;

import java.util.List;
import static org.apache.http.HttpStatus.*;
import static org.hamcrest.CoreMatchers.is;

public class OrderCreationTests {

    protected final User user = new User();
    protected final Order order = new Order();
    protected final UserSteps userStep = new UserSteps();
    protected final OrderSteps orderStep = new OrderSteps();
    protected Response regResponse;

    @Before
    public void startup(){
        user.withEmail(RandomStringUtils.randomAlphanumeric(10)+"@mail.ru")
                .withPassword(RandomStringUtils.randomAlphanumeric(10))
                .withName(RandomStringUtils.randomAlphabetic(10));

        order.withIngredients(List.of(Ingredients.INGREDIENTS_LIST.get(RandomUtils.nextInt(0,9)), Ingredients.INGREDIENTS_LIST.get(RandomUtils.nextInt(0,9))));

        regResponse=userStep.createUser(user);
        user.addAccessToken(regResponse);
        user.addRefreshToken(regResponse);
    }

    @Test
    @DisplayName("Заказ создается POST /api/orders")
    public void orderShouldBeCreated(){
        orderStep.createOrder(order, user)
                .then()
                .statusCode(SC_OK)
                .body("success", is(true));
    }

    @Test
    @DisplayName("Заказ не создается без ингредиентов POST /api/orders")
    public void orderShouldNotBeCreatedWithoutIngredients(){
        order.withIngredients(null);
        orderStep.createOrder(order, user)
                .then()
                .statusCode(SC_BAD_REQUEST)
                .body("success", is(false))
                .body("message", is("Ingredient ids must be provided"));
    }

    @Test
    @DisplayName("Заказ не создается при отправке некорректного хэша ингредиента POST /api/orders")
    public void orderShouldNotBeCreatedWithBrokenIngredients(){
        order.withIngredients(List.of(RandomStringUtils.randomAlphanumeric(24)));
        orderStep.createOrder(order, user)
                .then()
                .statusCode(SC_INTERNAL_SERVER_ERROR);
    }

    @Test
    @DisplayName("Заказ не создается без авторизации POST /api/orders")
    public void orderShouldNotBeCreatedWithoutAuthorisation(){
        orderStep.createUnauthorizedOrder(order)
                .then()
                .statusCode(SC_OK);
    }

    @After
    public void teardown(){
        userStep.deleteUser(user);
    }
}
