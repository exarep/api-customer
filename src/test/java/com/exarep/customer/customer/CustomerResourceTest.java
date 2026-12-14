package com.exarep.customer.customer;

import static io.restassured.RestAssured.given;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.hamcrest.Matchers.allOf;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.endsWith;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.everyItem;
import static org.hamcrest.Matchers.greaterThanOrEqualTo;
import static org.hamcrest.Matchers.hasItem;
import static org.hamcrest.Matchers.hasItems;
import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.lessThan;
import static org.hamcrest.Matchers.not;
import static org.hamcrest.Matchers.notNullValue;
import static org.hamcrest.Matchers.nullValue;

import com.exarep.customer.security.Roles;
import io.quarkus.test.junit.QuarkusTest;
import io.quarkus.test.security.TestSecurity;
import io.restassured.http.ContentType;
import java.util.List;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

@QuarkusTest
class CustomerResourceTest {

    private static final String CUSTOMERS = "/api/v1/customers";

    private static final String NEW_INDIVIDUAL = """
            {"customerType": "INDIVIDUAL", "firstName": " Pat ", "lastName": "Lee", "dateOfBirth": "1990-02-03"}
            """;

    private static final String NEW_BUSINESS = """
            {"customerType": "BUSINESS", "legalName": "Bluebonnet Farms LLC", "dbaName": "Bluebonnet Farms",
             "taxId": "75-7654321"}
            """;

    private static int create(String body) {
        return given().contentType(ContentType.JSON).body(body)
                .when().post(CUSTOMERS)
                .then().statusCode(201)
                .extract().path("customerId");
    }

    @Nested
    @TestSecurity(user = "reader", roles = Roles.CUSTOMER_READ)
    class Read {

        @Test
        void listReturnsBothTypesOrderedByDisplayName() {
            given().queryParam("size", 100)
                    .when().get(CUSTOMERS)
                    .then().statusCode(200)
                    .body("page", equalTo(0))
                    .body("size", equalTo(100))
                    .body("total", greaterThanOrEqualTo(6))
                    .body("customers.customerId", hasItems(1, 2, 3, 4, 5, 6))
                    .body("customers.customerType", hasItems("INDIVIDUAL", "BUSINESS"));
        }

        @Test
        void listFiltersByType() {
            given().queryParam("type", "BUSINESS").queryParam("size", 100)
                    .when().get(CUSTOMERS)
                    .then().statusCode(200)
                    .body("customers.customerType", everyItem(equalTo("BUSINESS")))
                    .body("customers.customerId", hasItems(4, 5, 6))
                    .body("customers.customerId", not(hasItem(1)));
        }

        @Test
        void listSearchesDisplayNameCaseInsensitively() {
            given().queryParam("search", "  lone STAR ")
                    .when().get(CUSTOMERS)
                    .then().statusCode(200)
                    .body("total", equalTo(1))
                    .body("customers[0].customerId", equalTo(4));
        }

        @Test
        void listSearchesIndividualFullName() {
            given().queryParam("search", "es nguy")
                    .when().get(CUSTOMERS)
                    .then().statusCode(200)
                    .body("total", equalTo(1))
                    .body("customers[0].customerId", equalTo(2));
        }

        @Test
        void listOrdersByDisplayNameAcrossTypes() {
            List<Integer> ids = given().queryParam("size", 100)
                    .when().get(CUSTOMERS)
                    .then().statusCode(200)
                    .extract().path("customers.customerId");
            // Ashley Johnson, Gulf Coast Logistics Inc, Hill Country Dental PLLC, James Nguyen,
            // Lone Star Bakery LLC, Maria Garcia
            List<Integer> testRows = ids.stream().filter(id -> id <= 6).toList();
            assertEquals(List.of(3, 5, 6, 2, 4, 1), testRows);
        }

        @Test
        void listTreatsLikeWildcardsLiterally() {
            given().queryParam("search", "%")
                    .when().get(CUSTOMERS)
                    .then().statusCode(200)
                    .body("total", equalTo(0));
        }

        @Test
        void listPages() {
            int first = given().queryParam("type", "BUSINESS").queryParam("page", 0).queryParam("size", 1)
                    .when().get(CUSTOMERS)
                    .then().statusCode(200)
                    .body("page", equalTo(0))
                    .body("size", equalTo(1))
                    .body("customers", hasSize(1))
                    .body("total", greaterThanOrEqualTo(3))
                    .extract().path("customers[0].customerId");

            given().queryParam("type", "BUSINESS").queryParam("page", 1).queryParam("size", 1)
                    .when().get(CUSTOMERS)
                    .then().statusCode(200)
                    .body("page", equalTo(1))
                    .body("customers", hasSize(1))
                    .body("customers[0].customerId", not(equalTo(first)));
        }

        @Test
        void listPastTheEndIsEmpty() {
            given().queryParam("search", "Ashley Johnson").queryParam("page", 1)
                    .when().get(CUSTOMERS)
                    .then().statusCode(200)
                    .body("total", equalTo(1))
                    .body("customers", hasSize(0));
        }

        @Test
        void listRejectsUnknownType() {
            given().queryParam("type", "GOVERNMENT").when().get(CUSTOMERS).then().statusCode(400);
        }

        @Test
        void listRejectsNegativePage() {
            given().queryParam("page", -1).when().get(CUSTOMERS).then().statusCode(400);
        }

        @Test
        void listRejectsOversizedPage() {
            given().queryParam("size", 101).when().get(CUSTOMERS).then().statusCode(400);
        }

        @Test
        void getIndividual() {
            given().when().get(CUSTOMERS + "/1")
                    .then().statusCode(200)
                    .body("customerType", equalTo("INDIVIDUAL"))
                    .body("customerId", equalTo(1))
                    .body("displayName", equalTo("Maria Garcia"))
                    .body("firstName", equalTo("Maria"))
                    .body("lastName", equalTo("Garcia"))
                    .body("dateOfBirth", equalTo("1985-04-12"))
                    .body("email", nullValue())
                    .body("legalName", nullValue())
                    .body("createdAt", notNullValue());
        }

        @Test
        void getBusiness() {
            given().when().get(CUSTOMERS + "/4")
                    .then().statusCode(200)
                    .body("customerType", equalTo("BUSINESS"))
                    .body("legalName", equalTo("Lone Star Bakery LLC"))
                    .body("dbaName", equalTo("Lone Star Bakery"))
                    .body("taxId", equalTo("74-1234567"))
                    .body("firstName", nullValue());
        }

        @Test
        void getMissingIs404() {
            given().when().get(CUSTOMERS + "/999999999").then().statusCode(404);
        }

        @Test
        void readerCannotCreate() {
            given().contentType(ContentType.JSON).body(NEW_INDIVIDUAL)
                    .when().post(CUSTOMERS).then().statusCode(403);
        }

        @Test
        void readerCannotUpdate() {
            given().contentType(ContentType.JSON).body(NEW_INDIVIDUAL)
                    .when().put(CUSTOMERS + "/1").then().statusCode(403);
        }

        @Test
        void readerCannotDelete() {
            given().when().delete(CUSTOMERS + "/1").then().statusCode(403);
        }
    }

    @Nested
    @TestSecurity(user = "writer", roles = {Roles.CUSTOMER_READ, Roles.CUSTOMER_WRITE})
    class Write {

        @Test
        void createIndividual() {
            int customerId = given().contentType(ContentType.JSON).body(NEW_INDIVIDUAL)
                    .when().post(CUSTOMERS)
                    .then().statusCode(201)
                    .header("Location", containsString(CUSTOMERS + "/"))
                    .body("customerType", equalTo("INDIVIDUAL"))
                    .body("customerId", greaterThanOrEqualTo(2000000000))
                    .body("firstName", equalTo("Pat"))
                    .body("displayName", equalTo("Pat Lee"))
                    .body("createdAt", notNullValue())
                    .extract().path("customerId");

            given().when().get(CUSTOMERS + "/" + customerId)
                    .then().statusCode(200)
                    .body("dateOfBirth", equalTo("1990-02-03"));
        }

        @Test
        void createBusinessReturnsLocation() {
            var response = given().contentType(ContentType.JSON).body(NEW_BUSINESS)
                    .when().post(CUSTOMERS)
                    .then().statusCode(201);
            int customerId = response.extract().path("customerId");
            response.header("Location", endsWith(CUSTOMERS + "/" + customerId))
                    .body("customerType", equalTo("BUSINESS"))
                    .body("customerId", allOf(greaterThanOrEqualTo(1000000000), lessThan(2000000000)))
                    .body("displayName", equalTo("Bluebonnet Farms LLC"))
                    .body("dbaName", equalTo("Bluebonnet Farms"))
                    .body("taxId", equalTo("75-7654321"));
        }

        @Test
        void createStoresBlankOptionalFieldsAsNull() {
            given().contentType(ContentType.JSON)
                    .body("""
                            {"customerType": "BUSINESS", "legalName": "Blank Co", "dbaName": "  ", "taxId": ""}
                            """)
                    .when().post(CUSTOMERS)
                    .then().statusCode(201)
                    .body("dbaName", nullValue())
                    .body("taxId", nullValue());
        }

        @Test
        void createWithoutTypeIs400() {
            given().contentType(ContentType.JSON)
                    .body("{\"firstName\": \"A\", \"lastName\": \"B\"}")
                    .when().post(CUSTOMERS).then().statusCode(400);
        }

        @Test
        void createWithUnknownTypeIs400() {
            given().contentType(ContentType.JSON)
                    .body("{\"customerType\": \"GOVERNMENT\"}")
                    .when().post(CUSTOMERS).then().statusCode(400);
        }

        @Test
        void createWithoutBodyIs400() {
            given().contentType(ContentType.JSON).when().post(CUSTOMERS).then().statusCode(400);
        }

        @Test
        void createIndividualMissingNamesIs400() {
            given().contentType(ContentType.JSON)
                    .body("{\"customerType\": \"INDIVIDUAL\", \"firstName\": \" \"}")
                    .when().post(CUSTOMERS)
                    .then().statusCode(400)
                    .body(containsString("First name is required"))
                    .body(containsString("Last name is required"));
        }

        @Test
        void createWithFutureDateOfBirthIs400() {
            given().contentType(ContentType.JSON)
                    .body(NEW_INDIVIDUAL.replace("1990-02-03", "2999-01-01"))
                    .when().post(CUSTOMERS).then().statusCode(400)
                    .body(containsString("Date of birth must be in the past"));
        }

        @Test
        void createBusinessWithInvalidTaxIdIs400() {
            given().contentType(ContentType.JSON)
                    .body(NEW_BUSINESS.replace("75-7654321", "757654321"))
                    .when().post(CUSTOMERS).then().statusCode(400)
                    .body(containsString("Tax ID must be a federal EIN"));
        }

        @Test
        void createBusinessWithoutLegalNameIs400() {
            given().contentType(ContentType.JSON)
                    .body("{\"customerType\": \"BUSINESS\"}")
                    .when().post(CUSTOMERS).then().statusCode(400)
                    .body(containsString("Legal name is required"));
        }

        @Test
        void updateIndividual() {
            int customerId = create(NEW_INDIVIDUAL);
            given().contentType(ContentType.JSON)
                    .body("""
                            {"customerType": "INDIVIDUAL", "firstName": "Pat", "lastName": "Lee-Smith"}
                            """)
                    .when().put(CUSTOMERS + "/" + customerId)
                    .then().statusCode(200)
                    .body("customerId", equalTo(customerId))
                    .body("displayName", equalTo("Pat Lee-Smith"))
                    .body("dateOfBirth", nullValue());

            given().queryParam("search", "lee-smith").when().get(CUSTOMERS)
                    .then().statusCode(200).body("customers.customerId", hasItem(customerId));
        }

        @Test
        void updateBusiness() {
            int customerId = create(NEW_BUSINESS);
            given().contentType(ContentType.JSON)
                    .body(NEW_BUSINESS.replace("Bluebonnet Farms LLC", "Bluebonnet Ranch LLC"))
                    .when().put(CUSTOMERS + "/" + customerId)
                    .then().statusCode(200)
                    .body("legalName", equalTo("Bluebonnet Ranch LLC"))
                    .body("displayName", equalTo("Bluebonnet Ranch LLC"));
        }

        @Test
        void updateCannotChangeType() {
            int customerId = create(NEW_INDIVIDUAL);
            given().contentType(ContentType.JSON).body(NEW_BUSINESS)
                    .when().put(CUSTOMERS + "/" + customerId)
                    .then().statusCode(409)
                    .body("detail", containsString("cannot be changed to BUSINESS"));

            given().when().get(CUSTOMERS + "/" + customerId)
                    .then().statusCode(200).body("customerType", equalTo("INDIVIDUAL"));
        }

        @Test
        void updateMissingIs404() {
            given().contentType(ContentType.JSON).body(NEW_INDIVIDUAL)
                    .when().put(CUSTOMERS + "/999999999").then().statusCode(404);
        }

        @Test
        void updateInvalidIs400() {
            given().contentType(ContentType.JSON)
                    .body("{\"customerType\": \"INDIVIDUAL\", \"firstName\": \"\", \"lastName\": \"B\"}")
                    .when().put(CUSTOMERS + "/1").then().statusCode(400)
                    .body(containsString("First name is required"));
        }

        @Test
        void deleteIndividualRemovesIt() {
            int customerId = create(NEW_INDIVIDUAL);
            given().when().delete(CUSTOMERS + "/" + customerId).then().statusCode(204);
            given().when().get(CUSTOMERS + "/" + customerId).then().statusCode(404);
        }

        @Test
        void deleteBusinessRemovesIt() {
            int customerId = create(NEW_BUSINESS);
            given().when().delete(CUSTOMERS + "/" + customerId).then().statusCode(204);
            given().when().get(CUSTOMERS + "/" + customerId).then().statusCode(404);
        }

        @Test
        void deleteMissingIs404() {
            given().when().delete(CUSTOMERS + "/999999999").then().statusCode(404);
        }
    }

    @Nested
    @TestSecurity(user = "nobody", roles = "unrelated")
    class NoRole {

        @Test
        void listIs403() {
            given().when().get(CUSTOMERS).then().statusCode(403);
        }

        @Test
        void getIs403() {
            given().when().get(CUSTOMERS + "/1").then().statusCode(403);
        }
    }

    @Nested
    class Anonymous {

        @Test
        void listIs401() {
            given().when().get(CUSTOMERS).then().statusCode(401);
        }

        @Test
        void getIs401() {
            given().when().get(CUSTOMERS + "/1").then().statusCode(401);
        }

        @Test
        void createIs401() {
            given().contentType(ContentType.JSON).body(NEW_INDIVIDUAL).when().post(CUSTOMERS).then().statusCode(401);
        }

        @Test
        void updateIs401() {
            given().contentType(ContentType.JSON).body(NEW_INDIVIDUAL).when().put(CUSTOMERS + "/1").then().statusCode(401);
        }

        @Test
        void deleteIs401() {
            given().when().delete(CUSTOMERS + "/1").then().statusCode(401);
        }
    }
}
