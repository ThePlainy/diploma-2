import io.qameta.allure.junit4.DisplayName;
import io.restassured.response.Response;
import models.User;
import org.apache.commons.lang3.RandomStringUtils;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import steps.UserSteps;

import static org.apache.http.HttpStatus.*;
import static org.hamcrest.CoreMatchers.is;

public class UserCreationTests {

    protected final User user = new User();
    protected final UserSteps userStep = new UserSteps();
    protected Response tempResponse;

    @Before
    public void startup(){
        user.withEmail(RandomStringUtils.randomAlphanumeric(10)+"@mail.ru")
                .withPassword(RandomStringUtils.randomAlphanumeric(10))
                .withName(RandomStringUtils.randomAlphabetic(10));
    }

    @Test
    @DisplayName("Пользователь создается POST /api/auth/register")
    public void uniqueUserShouldBeCreated(){
        tempResponse=userStep.createUser(user);
        user.addAccessToken(tempResponse);
        user.addRefreshToken(tempResponse);

        tempResponse.then()
                .statusCode(SC_OK)
                .body("success", is(true));
    }

    @Test
    @DisplayName("Дублер существующего пользователя не создается POST /api/auth/register")
    public void userShouldNotBeDoubled(){
        tempResponse=userStep.createUser(user);
        user.addAccessToken(tempResponse);
        user.addRefreshToken(tempResponse);

        userStep.createUser(user).then()
                .statusCode(SC_FORBIDDEN)
                .body("success", is(false))
                .body("message", is("User already exists"));
    }

    @Test
    @DisplayName("Пользователь не создается без email POST /api/auth/register")
    public void userShouldNotBeCreatedWithoutEmail(){
        user.withEmail("");
        userStep.createUser(user).then()
                .statusCode(SC_FORBIDDEN)
                .body("success", is(false))
                .body("message", is("Email, password and name are required fields"));
    }

    @Test
    @DisplayName("Пользователь не создается без пароля POST /api/auth/register")
    public void userShouldNotBeCreatedWithoutPassword(){
        user.withPassword("");
        userStep.createUser(user).then()
                .statusCode(SC_FORBIDDEN)
                .body("success", is(false))
                .body("message", is("Email, password and name are required fields"));
    }

    @Test
    @DisplayName("Пользователь не создается без имени POST /api/auth/register")
    public void userShouldNotBeCreatedWithoutName(){
        user.withName("");
        userStep.createUser(user).then()
                .statusCode(SC_FORBIDDEN)
                .body("success", is(false))
                .body("message", is("Email, password and name are required fields"));
    }

    @Test
    @DisplayName("Пользователь не создается без поля email POST /api/auth/register")
    public void userShouldNotBeCreatedWithoutEmailField(){
        user.withEmail(null);
        userStep.createUser(user).then()
                .statusCode(SC_FORBIDDEN)
                .body("success", is(false))
                .body("message", is("Email, password and name are required fields"));
    }

    @Test
    @DisplayName("Пользователь не создается без поля пароля POST /api/auth/register")
    public void userShouldNotBeCreatedWithoutPasswordField(){
        user.withPassword(null);
        userStep.createUser(user).then()
                .statusCode(SC_FORBIDDEN)
                .body("success", is(false))
                .body("message", is("Email, password and name are required fields"));
    }

    @Test
    @DisplayName("Пользователь не создается без поля имени POST /api/auth/register")
    public void userShouldNotBeCreatedWithoutNameField(){
        user.withName(null);
        userStep.createUser(user).then()
                .statusCode(SC_FORBIDDEN)
                .body("success", is(false))
                .body("message", is("Email, password and name are required fields"));
    }

    @After
    public void teardown(){
        userStep.deleteUser(user);
    }
}
