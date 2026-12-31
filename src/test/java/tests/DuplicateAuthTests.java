package tests;

import io.restassured.http.ContentType;
import org.testng.annotations.Test;

import static io.restassured.RestAssured.given;

public class DuplicateAuthTests {

    private String accessToken;
    @Test
    public void getAccessToken()
    {
         accessToken = given()
                .baseUri("https://dummyjson.com")
                .contentType(ContentType.JSON)
                .body("{\"username\": \"emilys\", \"password\": \"emilyspass\"}")
                .when()
                .post("/auth/login")
                .then()
                .statusCode(200)
                .extract()
                .path("accessToken");
        System.out.println(accessToken);

    }

    @Test(dependsOnMethods = {"getAccessToken"})
    public void fetchUserNameUsingAccessToken()
    {
        String userName = given()
                .baseUri("https://dummyjson.com")
                .header("Authorization", "Bearer " +accessToken)
                .when()
                .get("/auth/me")
                .then()
                .statusCode(200)
                .extract()
                .path("username");
        System.out.println(userName);
    }
}
