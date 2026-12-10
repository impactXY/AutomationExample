package api;

import flows.UserFlows;
import io.restassured.path.json.JsonPath;
import io.restassured.response.Response;
import org.testng.Assert;
import org.testng.annotations.Test;

import static io.restassured.RestAssured.given;

public class AccountApiTest {
    private static final String BASE_URI = "https://automationexercise.com/api";

    private Response createAccount(String email, String pass) {
        return given()
                    .baseUri(BASE_URI)
                    .formParam("name", "Test User")
                    .formParam("email", email)
                    .formParam("password", pass)
                    .formParam("title", "Mr")
                    .formParam("birth_date", "10")
                    .formParam("birth_month", "May")
                    .formParam("birth_year", "1998")
                    .formParam("firstname", "Test")
                    .formParam("lastname", "User")
                    .formParam("company", "Test Company")
                    .formParam("address1", "Str Testului 1")
                    .formParam("address2", "")
                    .formParam("country", "Romania")
                    .formParam("zipcode", "076236")
                    .formParam("state", "Bucharest")
                    .formParam("city", "Bucharest")
                    .formParam("mobile_number", "40712345678")
                .when()
                    .post("/createAccount")
                .then()
                    .statusCode(200)
                    .extract().response();
    }

    private Response deleteAccount(String email, String pass) {
        return given()
                    .baseUri(BASE_URI)
                    .formParam("email", email)
                    .formParam("password", pass)
                .when()
                    .delete("/deleteAccount")
                .then()
                    .statusCode(200)
                    .extract().response();
    }



    @Test
    public void verifyNewAccount() {
        String email = UserFlows.uniqueEmail();
        String pass = UserFlows.uniquePassword();

        Response createResponse = createAccount(email, pass);
        JsonPath createJson = JsonPath.from(createResponse.asString());
        Assert.assertEquals(createJson.getInt("responseCode"), 201, "Wrong responseCode on create");
        Assert.assertEquals(createJson.getString("message"), "User created!", "Wrong message on create");


        Response deleteResponse = deleteAccount(email, pass);
        JsonPath deleteJson = JsonPath.from(deleteResponse.asString());
        Assert.assertEquals(deleteJson.getInt("responseCode"), 200, "Wrong responseCode on delete");
        Assert.assertEquals(deleteJson.getString("message"), "Account deleted!", "Wrong message on delete");
    }

    @Test(groups = "smoke")
    public void verifyCorrectLogin() {
        String email = UserFlows.uniqueEmail();
        String pass = UserFlows.uniquePassword();

        createAccount(email, pass);

        Response response = given()
                    .baseUri(BASE_URI)
                    .formParam("email", email)
                    .formParam("password", pass)
                .when()
                    .post("/verifyLogin")
                .then()
                    .statusCode(200)
                    .extract().response();

        JsonPath json = JsonPath.from(response.asString());
        Assert.assertEquals(json.getInt("responseCode"), 200, "Wrong responseCode on login");
        Assert.assertEquals(json.getString("message"), "User exists!", "Wrong message on login");

        deleteAccount(email, pass);
    }

    @Test public void verifyIncorrectLogin() {
        Response response = given()
                    .baseUri(BASE_URI)
                    .formParam("email", UserFlows.uniqueEmail())
                    .formParam("password", UserFlows.uniquePassword())
                .when()
                    .post("/verifyLogin")
                .then()
                    .statusCode(200)
                    .extract().response();

        JsonPath json = JsonPath.from(response.asString());
        Assert.assertEquals(json.getInt("responseCode"), 404, "Wrong responseCode on invalid login");
        Assert.assertEquals(json.getString("message"), "User not found!", "Wrong message on invalid login");
    }
}
