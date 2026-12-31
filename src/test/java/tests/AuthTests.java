package tests;
import io.restassured.http.ContentType;
import org.testng.annotations.Test;
import static io.restassured.RestAssured.given;
public class AuthTests {
   // @Test
    public void authTest()
    {
        String token = given()
                .baseUri("https://dummyjson.com")
                .contentType(ContentType.JSON)
                .body("{\"username\": \"emilys\", \"password\": \"emilyspass\"}")
                .when()
                .post("/auth/login")
                .then()
                .statusCode(200)
                .extract()
                .path("accessToken");

        System.out.println("My Token: " + token);
        String username = given()
                .baseUri("https://dummyjson.com")
                .header("Authorization", "Bearer " + token)
                .when()
                .get("/auth/me")
                .then()
                .statusCode(200)
                .extract()
                .path("username");
        System.out.println("Logged in as: "+username);
    }
    @Test
    public void noTestToken()
    {
        String username = given()
                .baseUri("https://dummyjson.com")
                .when()
                .get("/auth/me")
                .then()
                .assertThat()
                .statusCode(401)
                .extract()
                .path("message");
        System.out.println(username);
    }
    @Test
    public void invalidToken()
    {
        String username = given()
                .baseUri("https://dummyjson.com")
                .header("Authorization","Bearer invalid123")
                .when()
                .get("/auth/me")
                .then()
                .assertThat()
                .statusCode(401)
                .extract()
                .path("message");
        System.out.println(username);
    }
}
