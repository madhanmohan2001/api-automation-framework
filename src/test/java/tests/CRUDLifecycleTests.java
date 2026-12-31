package tests;

import base.BaseApi;
import io.restassured.response.Response;
import org.testng.Assert;
import org.testng.annotations.Test;
import pojos.Post;

import static io.restassured.RestAssured.given;


public class CRUDLifecycleTests extends BaseApi {

    @Test
    public void createAPostRequest() {
        Post post = new Post(1, 1, "Fresh", "empty");
        Response response = given()
                .spec(requestSpecification)
                .body(post)
                .when()
                .post("/posts")
                .then()
                .statusCode(201)
                .extract()
                .response();
        System.out.println("Post request successful");

        int id = response.jsonPath().get("id");
        //System.out.println(id);

        String title = response.jsonPath().get("title");
        Assert.assertEquals(title,"Fresh","Title Mismatch");
        //System.out.println("Title: "+title);

        Post post1 = response.as(Post.class);
       // System.out.println(post1.getId());


        // PUT - Update a resource

        Post updatedPost = new Post(1,1,"Updated Title","empty");
        Response updatedResponse = given()
                .spec(requestSpecification)
                .body(updatedPost)
                .when()
                .put("/posts/1")
                .then()
                .statusCode(200)
                .extract()
                .response();

        String updatedTitleFromResponse = updatedResponse.jsonPath().get("title");
        System.out.println("updated title from response: "+updatedTitleFromResponse);
        Assert.assertEquals(updatedTitleFromResponse,"Updated Title","Incorrect Title");

        // DELETE
        Response deleteResponse =given()
                .spec(requestSpecification)
                .when()
                .delete("/posts/1")
                .then()
                .statusCode(200)
                .extract()
                .response();

        System.out.println("Delete Request Successful");
        Post deletePost = deleteResponse.as(Post.class);
        System.out.println(deletePost.getId());
        System.out.println(deletePost.getBody());
        System.out.println(deletePost.getTitle());


    }


}
