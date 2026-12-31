package tests;

import base.BaseApi;
import io.restassured.response.Response;
import io.restassured.response.ValidatableResponse;
import org.testng.Assert;
import org.testng.annotations.Test;
import pojos.Comment;

import java.util.List;

import static io.restassured.RestAssured.*;
import static io.restassured.module.jsv.JsonSchemaValidator.matchesJsonSchemaInClasspath;
public class CommentTests extends BaseApi {

    @Test
    public void filteredList_Pojo_Schema_Test()
    {
        Response response =given()
                .spec(requestSpecification)
                .queryParam("postId",1)
                .when()
                .get("/comments")
                .then()
                .spec(responseSpecification)
                .assertThat()
                .body(matchesJsonSchemaInClasspath(
                        "comments-schema.json"))
                .extract()
                .response();

        List<Comment>allComments =
                response.jsonPath().getList("$",Comment.class);

        Assert.assertEquals(allComments.size(),5,
                "Incorrect list size");

    }

}
