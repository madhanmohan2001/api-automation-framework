package tests;

import base.BaseApi;
import io.restassured.response.Response;
import org.testng.Assert;
import org.testng.annotations.Test;

import static io.restassured.RestAssured.given;
import static io.restassured.module.jsv.JsonSchemaValidator.matchesJsonSchemaInClasspath;


public class PostTests extends BaseApi {


    @Test
    public void happy_path_test()
    {

                given()
                        .spec(requestSpecification)
                        .pathParam("id",1)
                        .when()
                        .get("/posts/{id}")
                        .then()
                        .spec(responseSpecification)
                        .assertThat()
                        .body(matchesJsonSchemaInClasspath
                                ("post-schema.json"));
    }


    @Test
    public void negative_test()
    {
        Response response = given()
                .spec(requestSpecification)
                .pathParam("id","999999")
                .when()
                .get("/posts/{id}");
        Assert.assertEquals
                (response.getStatusCode(),404,
                        "Invalid Status code!");
    }
}
