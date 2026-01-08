import io.qameta.allure.junit4.DisplayName;
import io.restassured.response.Response;
import models.User;
import org.apache.commons.lang3.RandomStringUtils;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import steps.UserSteps;

import static org.apache.http.HttpStatus.SC_OK;
import static org.apache.http.HttpStatus.SC_UNAUTHORIZED;
import static org.hamcrest.CoreMatchers.is;

public class UserLoginTests {

    protected final User user = new User();
    protected final UserSteps userStep = new UserSteps();
    protected Response regResponse;

    @Before
    public void startup(){
        user.withEmail(RandomStringUtils.randomAlphanumeric(10)+"@mail.ru")
                .withPassword(RandomStringUtils.randomAlphanumeric(10))
                .withName(RandomStringUtils.randomAlphabetic(10));

        regResponse=userStep.createUser(user);
        user.addAccessToken(regResponse);
        user.addRefreshToken(regResponse);
    }

    @Test
    @DisplayName("Пользователь может залогинится POST /api/auth/login")
    public void userShouldLogin(){
        userStep.loginUser(user).then()
                .statusCode(SC_OK)
                .body("success", is(true));
    }

    @Test
    @DisplayName("Пользователь не может залогиниться с некорректным email POST /api/auth/login")
    public void userShouldNotLoginWithWrongEmail(){
        user.withEmail(RandomStringUtils.randomAlphanumeric(10)+"@mail.ru");
        userStep.loginUser(user).then()
                .statusCode(SC_UNAUTHORIZED)
                .body("success", is(false))
                .body("message", is("email or password are incorrect"));
    }

    @Test
    @DisplayName("Пользователь не может залогиниться с некорректным паролем POST /api/auth/login")
    public void userShouldNotLoginWithWrongPassword(){
        user.withPassword(RandomStringUtils.randomAlphanumeric(10));
        userStep.loginUser(user).then()
                .statusCode(SC_UNAUTHORIZED)
                .body("success", is(false))
                .body("message", is("email or password are incorrect"));
    }

    @After
    public void teardown(){
        userStep.deleteUser(user);
    }
}
