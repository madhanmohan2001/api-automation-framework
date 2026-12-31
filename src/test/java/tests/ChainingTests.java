package tests;

import base.BaseApi;
import io.restassured.response.Response;
import org.testng.Assert;
import org.testng.annotations.Test;
import pojos.Comment;
import pojos.Post;

import java.util.List;

import static io.restassured.RestAssured.given;

public class ChainingTests extends BaseApi {

    @Test
    public void apiChainingTest()
    {
        Response response = given()
                .spec(requestSpecification)
                .queryParam("userId",1)
                .when()
                .get("/posts")
                .then()
                .spec(responseSpecification)
                .extract()
                .response();
        List<Post> allPosts = response.jsonPath().getList("$",Post.class);
        int firstPostId = allPosts.get(0).getId();

        Response response1 = given()
                .spec(requestSpecification)
                .queryParam("postId",firstPostId)
                .when()
                .get("/comments")
                .then()
                .spec(responseSpecification)
                .extract()
                .response();

        List<Comment>allPosts1 = response1.jsonPath().getList("$",Comment.class);
        Assert.assertEquals(allPosts1.size(),5,"Invalid Comments");
    }
}
