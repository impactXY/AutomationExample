package api;
import static io.restassured.RestAssured.given;

import io.restassured.path.json.JsonPath;
import io.restassured.response.Response;
import org.testng.Assert;
import org.testng.annotations.Test;

import java.util.List;

public class ProductsApiTest {
    private static final String BASE_URI = "https://automationexercise.com/api";

    @Test(groups = "smoke")
    public void getAllProductsReturned() {
        Response response = given()
                    .baseUri(BASE_URI)
                .when()
                    .get("/productsList")
                .then()
                    .statusCode(200)
                    .extract().response();

        JsonPath json = JsonPath.from(response.asString());
        Assert.assertEquals(json.getInt("responseCode"), 200, "Wrong responseCode");

        List<Object> products = json.getList("products");
        Assert.assertFalse(products.isEmpty(), "Product list is empty");
    }

    @Test
    public void postInProductsList() {
        Response response = given()
                .baseUri(BASE_URI)
                            .when()
                .post("/productsList")
                            .then()
                .statusCode(200)
                .extract().response();

        JsonPath json = JsonPath.from(response.asString());
        Assert.assertEquals(json.getInt("responseCode"), 405, "Wrong responseCode");

        Assert.assertEquals(json.getString("message"),
                "This request method is not supported.",
                "Wrong error message.");
    }

    @Test
    public void searchProducts() {
        String term = "jean";
        Response response = given()
                    .baseUri(BASE_URI)
                    .formParam("search_product", term)
                .when()
                    .post("/searchProduct")
                .then()
                    .statusCode(200)
                    .extract().response();

        JsonPath json = JsonPath.from(response.asString());
        Assert.assertEquals(json.getInt("responseCode"), 200, "Wrong responseCode");

        List<String> products = json.getList("products.name");
        Assert.assertFalse(products.isEmpty(), "Product name list is empty");

        for(String name : products)
            Assert.assertTrue(name.toLowerCase().contains(term),
                    "Product '" + name + "' does not match search term '" + term + "'");
    }

    @Test
    public void searchWithNoParameter(){
        Response response = given()
                    .baseUri(BASE_URI)
                .when()
                    .post("/searchProduct")
                .then()
                    .statusCode(200)
                    .extract().response();

        JsonPath json = JsonPath.from(response.asString());
        Assert.assertEquals(json.getInt("responseCode"), 400, "Expected error 400 for missing parameter");

        Assert.assertEquals(json.getString("message"),
                "Bad request, search_product parameter is missing in POST request.",
                "Wrong error message for missing parameter.");
    }
}
