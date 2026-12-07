package vn.iotstar;

import static org.hamcrest.Matchers.greaterThanOrEqualTo;
import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.is;
import static org.hamcrest.Matchers.notNullValue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest
@AutoConfigureMockMvc
@TestPropertySource(properties = {
        "spring.datasource.driver-class-name=org.h2.Driver",
        "spring.datasource.url=jdbc:h2:mem:graphql_testdb;DB_CLOSE_DELAY=-1;MODE=MySQL",
        "spring.datasource.username=sa",
        "spring.datasource.password=",
        "spring.jpa.hibernate.ddl-auto=create-drop",
        "spring.jpa.properties.hibernate.dialect=org.hibernate.dialect.H2Dialect"
})
class GraphqlAndRestApiTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void testGraphqlQueriesAndMutations() throws Exception {
        // 1. Query all products (seeded from CommandLineRunner)
        String queryProducts = "{\"query\":\"{ products { id title description images amount } }\"}";
        mockMvc.perform(post("/apis/graphql")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(queryProducts))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.products", hasSize(greaterThanOrEqualTo(5))))
                .andExpect(jsonPath("$.data.products[0].title", is("Laptop IBM W540")));

        // 2. Query productById with nested account (slide page 14)
        String queryProductById = "{\"query\":\"{ productById(id: \\\"1\\\") { title amount account { fullName email images } } }\"}";
        mockMvc.perform(post("/apis/graphql")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(queryProductById))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.productById.title", is("Laptop IBM W540")))
                .andExpect(jsonPath("$.data.productById.account.fullName", is("Nguyễn Hữu Trung")))
                .andExpect(jsonPath("$.data.productById.account.email", is("trungnh@hcmute.edu.vn")));

        // 3. Query accounts with nested products
        String queryAccounts = "{\"query\":\"{ accounts { id fullName email products { id title } } }\"}";
        mockMvc.perform(post("/apis/graphql")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(queryAccounts))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.accounts[0].products", hasSize(greaterThanOrEqualTo(5))));

        // 4. Mutation createProduct (slide page 15)
        String createProductMutation = "{\"query\":\"mutation { createProduct(product: { title: \\\"Laptop 6\\\", accountId: \\\"1\\\", amount: 10, description: \\\"Test\\\", images: \\\"trung.jpg\\\" }) { id title description images amount account { fullName } } }\"}";
        mockMvc.perform(post("/apis/graphql")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(createProductMutation))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.createProduct.id", notNullValue()))
                .andExpect(jsonPath("$.data.createProduct.title", is("Laptop 6")))
                .andExpect(jsonPath("$.data.createProduct.account.fullName", is("Nguyễn Hữu Trung")));

        // 5. Mutation createAccount
        String createAccountMutation = "{\"query\":\"mutation { createAccount(account: { email: \\\"test@hcmute.edu.vn\\\", fullName: \\\"Sinh Viên Test\\\", address: \\\"Thủ Đức\\\" }) { id email fullName } }\"}";
        mockMvc.perform(post("/apis/graphql")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(createAccountMutation))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.createAccount.email", is("test@hcmute.edu.vn")));
    }

    @Test
    void testRestApiProductEndpoints() throws Exception {
        // 1. GET /api/product
        mockMvc.perform(get("/api/product"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(greaterThanOrEqualTo(5))));

        // 2. GET /api/product/1
        mockMvc.perform(get("/api/product/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title", is("Laptop IBM W540")));

        // 3. POST /api/product
        String newProductJson = "{\"title\":\"Chuột Logitech\",\"description\":\"Chuột không dây\",\"images\":\"mouse.jpg\",\"amount\":15}";
        String createdBody = mockMvc.perform(post("/api/product")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(newProductJson))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.title", is("Chuột Logitech")))
                .andReturn()
                .getResponse()
                .getContentAsString();

        // Extract created id
        Integer createdId = com.jayway.jsonpath.JsonPath.read(createdBody, "$.id");

        // 4. PUT /api/product/{id}
        String updateJson = "{\"title\":\"Chuột Logitech MX\",\"description\":\"Bản mới\",\"images\":\"mouse2.jpg\",\"amount\":25}";
        mockMvc.perform(put("/api/product/" + createdId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(updateJson))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title", is("Chuột Logitech MX")));

        // 5. DELETE /api/product/{id}
        mockMvc.perform(delete("/api/product/" + createdId))
                .andExpect(status().isNoContent());
    }
}
