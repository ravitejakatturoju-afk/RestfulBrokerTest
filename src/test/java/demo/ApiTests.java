package demo;

import io.restassured.RestAssured;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;

import static io.restassured.RestAssured.*;
import static org.hamcrest.Matchers.*;

public class ApiTests {

    @BeforeClass
    public void setup() {
        RestAssured.baseURI = "https://jsonplaceholder.typicode.com";
    }

    // Test GET /posts
    @Test
    public void testGetPosts() {
        given()
        .when()
            .get("/posts")
        .then()
            .statusCode(200)
            .body("size()", greaterThan(0));
    }

    // Test GET /comments
    @Test
    public void testGetComments() {
        given()
        .when()
            .get("/comments")
        .then()
            .statusCode(200)
            .body("size()", greaterThan(0));
    }

    // Test GET /users
    @Test
    public void testGetUsers() {
        given()
        .when()
            .get("/users")
        .then()
            .statusCode(200)
            .body("size()", greaterThan(0));
    }

    // Test POST /posts
    @Test
    public void testCreatePost() {
        String requestBody = "{ \"title\": \"foo\", \"body\": \"bar\", \"userId\": 1 }";

        given()
            .header("Content-type", "application/json")
            .body(requestBody)
        .when()
            .post("/posts")
        .then()
            .statusCode(201)
            .body("title", equalTo("foo"))
            .body("body", equalTo("bar"))
            .body("userId", equalTo(1));
    }

    // Test POST /comments
    @Test
    public void testCreateComment() {
        String requestBody = "{ \"postId\": 1, \"name\": \"test\", \"email\": \"test@example.com\", \"body\": \"Nice post!\" }";

        given()
            .header("Content-type", "application/json")
            .body(requestBody)
        .when()
            .post("/comments")
        .then()
            .statusCode(201)
            .body("name", equalTo("test"))
            .body("email", equalTo("test@example.com"))
            .body("body", equalTo("Nice post!"))
            .body("postId", equalTo(1));
    }

    // Test PUT /posts/1
    @Test
    public void testUpdatePost() {
        String requestBody = "{ \"id\": 1, \"title\": \"updated title\", \"body\": \"updated body\", \"userId\": 1 }";

        given()
            .header("Content-type", "application/json")
            .body(requestBody)
        .when()
            .put("/posts/1")
        .then()
            .statusCode(200)
            .body("title", equalTo("updated title"))
            .body("body", equalTo("updated body"))
            .body("userId", equalTo(1))
            .body("id", equalTo(1));
    }

    // Test API Workflow
    @Test
    public void testApiWorkflow() {
        // Create a new post (POST)
        String createBody = "{ \"title\": \"workflow\", \"body\": \"test body\", \"userId\": 2 }";
        int newPostId =
            given()
                .header("Content-type", "application/json")
                .body(createBody)
            .when()
                .post("/posts")
            .then()
                .statusCode(201)
                .body("title", equalTo("workflow"))
                .body("body", equalTo("test body"))
                .body("userId", equalTo(2))
                .extract().path("id");

        // The following GET will return 404 for the new post, so we check for that
        given()
        .when()
            .get("/posts/" + newPostId)
        .then()
            .statusCode(404);

        // Update an existing post (PUT) - use post ID 1 which exists
        int existingPostId = 1;
        String updateBody = "{ \"id\": " + existingPostId + ", \"title\": \"workflow-updated\", \"body\": \"updated body\", \"userId\": 2 }";
        given()
            .header("Content-type", "application/json")
            .body(updateBody)
        .when()
            .put("/posts/" + existingPostId)
        .then()
            .statusCode(200)
            .body("title", equalTo("workflow-updated"))
            .body("body", equalTo("updated body"))
            .body("id", equalTo(existingPostId));

        // Delete the new post (DELETE) - this will return 200 even for non-existing posts
        when()
            .delete("/posts/" + newPostId)
        .then()
            .statusCode(anyOf(is(200), is(204)));
    }
}