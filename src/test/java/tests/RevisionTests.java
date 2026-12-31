package tests;
import base.BaseApi;
import io.restassured.http.ContentType;
import io.restassured.response.Response;
import org.testng.Assert;
import org.testng.annotations.Test;
import pojos.Comment;
import pojos.Post;
import java.util.List;
import static io.restassured.RestAssured.given;
import static io.restassured.module.jsv.JsonSchemaValidator.matchesJsonSchemaInClasspath;
public class RevisionTests extends BaseApi {
    @Test
    public void createPostTest()
    {
        Post post = new Post(19,2,"Dark","Everything is connected");
        Response postResponse = given()
                .spec(requestSpecification)
                .body(post)
                .when()
                .post("/posts")
                .then()
                .statusCode(201)
                .extract()
                .response();
        // Deserialization
        Post postResponseObject = postResponse.as(Post.class);
        Assert.assertEquals(postResponseObject.getTitle()
        ,"Dark","Invalid Title");
        Assert.assertEquals(postResponseObject.getBody()
        ,"Everything is connected",
                "Invalid Title");
        Assert.assertEquals(postResponseObject.getUserId(),
                19,"Invalid userId");
        System.out.println("Post Request Successful");
    }

    @Test
    public void updateAndDeletePostTest()
    {
        //PUT
        Post post = new Post(19,2,"Dark Updated",
                "Everything is Connected");

        Response putResponse = given()
                .spec(requestSpecification)
                .body(post)
                .when()
                .put("/posts/19")
                .then()
                .statusCode(200)
                .extract()
                .response();
        Post post1 = putResponse.as(Post.class);
        Assert.assertEquals(post.getUserId(),19,"Invalid UserId");
        Assert.assertEquals(post1.getBody(),"Everything is Connected","Invalid body");
        Assert.assertEquals(post1.getTitle(),"Dark Updated","Invalid title");
        System.out.println("Put Request is successful");

        // Patch
        // .body("{\"username\": \"emilys\", \"password\": \"emilyspass\"}")
        Response response = given()
                .spec(requestSpecification)
                .body("{\"title\":\"GOT\"}")
                .when()
                .patch("/posts/19")
                .then()
                .statusCode(200)
                .extract()
                .response();
        Assert.assertEquals(response.jsonPath().get("title"),"GOT","Invalid Title");
        String body = response.jsonPath().get("body");
        Assert.assertFalse(body.isEmpty());
        System.out.println("Patch Request is Successful");

        // Delete
        Response deleteResponse = given()
                .spec(requestSpecification)
                .when()
                .delete("/posts/2")
                .then()
                .statusCode(200)
                .extract()
                .response();
        String temp = deleteResponse.jsonPath().get("body");
        Assert.assertNull(temp);
        System.out.println("Delete Response is Successful");
    }

    @Test
    public void getCommentsSchemaAndPojoTest()
    {
        Response response = given()
                .spec(requestSpecification)
                .queryParam("postId",1)
                .when()
                .get("/comments")
                .then()
                .spec(responseSpecification)
                .assertThat()
                .body(matchesJsonSchemaInClasspath
                        ("comments-schema.json"))
                .extract()
                .response();

        List<Comment> commentList =
                response.jsonPath().getList("$",
                        Comment.class);
        Assert.assertFalse(commentList.isEmpty());
        for(Comment eachComment:commentList)
        {
            if(eachComment.getPostId()!=1)
            {
                System.out.println(eachComment.getId());
                return;
            }
        }
        System.out.println("Get Comments Schema Pojo Test is passed");
    }

    @Test
    public void chainingAndNegativeTests()
    {
        Response response = given()
                .spec(requestSpecification)
                .when()
                .get("/posts/1")
                .then()
                .spec(responseSpecification)
                .extract()
                .response();
        int userId = response.jsonPath()
                .get("userId");

        Response newResponse = given()
                .spec(requestSpecification)
                .pathParam("userId",userId)
                .when()
                .get("/posts/{userId}")
                .then()
                .spec(responseSpecification)
                .extract()
                .response();

        Post post = newResponse.as(Post.class);
        Assert.assertNotNull(post.getTitle());

        // Negative Test
        Response negativeTestResponse
                = given()
                .spec(requestSpecification)
                .pathParam("id",99999)
                .when()
                .get("/posts/{id}")
                .then()
                .extract()
                .response();
        Assert.assertEquals(negativeTestResponse.getStatusCode(),404
        ,"Invalid Status code for Negative Test");
    }

    @Test
    public void jwtRevisionTest()
    {
        String accessToken = given()
                .baseUri("https://dummyjson.com")
                .contentType(ContentType.JSON)
                .body("{\"username\": \"emilys\", \"password\": \"emilyspass\"}")
                .when()
                .post("/auth/login")
                .then()
                .statusCode(200)
                .extract()
                .path("accessToken");

        System.out.println("Access Token: "+accessToken);

        Response response = given()
                .baseUri("https://dummyjson.com")
                .header("Authorization", "Bearer " + accessToken)
                .when()
                .get("/auth/me")
                .then()
                .statusCode(200)
                .extract()
                .response();

    String username = response.jsonPath().get("username");
        System.out.println(username);

    }
}
