package form_persistence;

import com.aventstack.extentreports.ExtentTest;
import com.aventstack.extentreports.markuputils.CodeLanguage;
import com.aventstack.extentreports.markuputils.MarkupHelper;
import com.fasterxml.jackson.databind.ObjectMapper;

import io.restassured.RestAssured;
import io.restassured.response.Response;
import reports.ExtentCucumberListener;
import utils.ConfigReader;

public class Helper {
	private Response response;
	private static final String BASE_URL = ConfigReader.getProperty("baseUrl");
	private static final String TENANT_ID = ConfigReader.getProperty("tenantId");
	private static final String AUTHOR = ConfigReader.getProperty("author");
	
	
	public static Response Post(String endpoint, String body) {
        return RestAssured.given()
        		.header("Content-Type", "application/json").header("X-TENANT-ID", TENANT_ID)
				.header("Author", AUTHOR).body(body).when().post(BASE_URL + endpoint).then().extract()
				.response();
        
    }
	
	public static Response GetAll(String endpoint) {
        return RestAssured.given()
        		.header("Content-Type", "application/json").header("X-TENANT-ID", TENANT_ID)
				.header("Author", AUTHOR).when().get(BASE_URL + endpoint).then().extract()
				.response();
    }
	
	public static Response GetwithID(String finalEndpoint, String ID) {
        return RestAssured.given()
        		.header("Content-Type", "application/json").header("X-TENANT-ID", TENANT_ID)
				.header("Author", AUTHOR).when().get(BASE_URL + finalEndpoint).then().extract()
				.response();
    }
	

    public static Response Put(String finalEndpoint, String body, String ID) {
        return RestAssured.given()
        		.header("Content-Type", "application/json").header("X-TENANT-ID", TENANT_ID)
				.header("Author", AUTHOR).body(body).when()
				.put(BASE_URL + finalEndpoint).then().extract().response();
    }

    public static Response Patch(String finalEndpoint, String body, String ID) {
        return RestAssured.given()
        		.header("Content-Type", "application/json").header("X-TENANT-ID", TENANT_ID)
				.header("Author", AUTHOR).body(body).when()
				.patch(BASE_URL + finalEndpoint).then().extract().response();
    }

    public static Response Delete(String finalEndpoint, String ID) {
        return RestAssured.given()
        		.header("Content-Type", "application/json").header("X-TENANT-ID", TENANT_ID)
				.header("Author", AUTHOR).when().delete(BASE_URL + finalEndpoint)
				.then().extract().response();
    }
}
	
