package vn.iotstar;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.greaterThanOrEqualTo;
import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.is;
import static org.hamcrest.Matchers.notNullValue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.web.servlet.MockMvc;

import com.jayway.jsonpath.JsonPath;

@SpringBootTest
@AutoConfigureMockMvc
@TestPropertySource(properties = {
        "spring.datasource.driver-class-name=org.h2.Driver",
        "spring.datasource.url=jdbc:h2:mem:graphql_m5_testdb;DB_CLOSE_DELAY=-1;MODE=MySQL",
        "spring.datasource.username=sa",
        "spring.datasource.password=",
        "spring.jpa.hibernate.ddl-auto=create-drop",
        "spring.jpa.properties.hibernate.dialect=org.hibernate.dialect.H2Dialect"
})
class GraphqlAndRestApiTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void testHomeQueriesAndThymeleafViews() throws Exception {
        // 1. Products sorted by price ascending
        String qPriceAsc = "{\"query\":\"{ productsByPriceAsc { id title price category { id name } } }\"}";
        mockMvc.perform(post("/apis/graphql")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(qPriceAsc))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.productsByPriceAsc", hasSize(greaterThanOrEqualTo(8))))
                .andExpect(jsonPath("$.data.productsByPriceAsc[0].title", is("Nồi cơm điện Sharp")))
                .andExpect(jsonPath("$.data.productsByPriceAsc[0].price", is(1250000.0)));

        // 2. Products by 1 category (Category 1 = Laptop -> 3 products)
        String qByCategory = "{\"query\":\"{ productsByCategory(categoryId: \\\"1\\\") { id title price category { name } } }\"}";
        mockMvc.perform(post("/apis/graphql")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(qByCategory))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.productsByCategory", hasSize(3)))
                .andExpect(jsonPath("$.data.productsByCategory[0].category.name", is("Laptop")));

        // 3. Thymeleaf pages render properly
        mockMvc.perform(get("/"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Tất cả sản phẩm (Giá từ thấp đến cao)")));

        mockMvc.perform(get("/admin/categories"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("CRUD Category (GraphQL + AJAX + Phân trang)")));

        mockMvc.perform(get("/admin/products"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("CRUD Product (GraphQL + AJAX + Phân trang)")));
    }

    @Test
    void testCrudSearchPaginationForCategoryAndProduct() throws Exception {
        // 1. Create Category
        String createCat = "{\"query\":\"mutation { createCategory(input: { name: \\\"Phụ kiện\\\", images: \\\"pk.jpg\\\" }) { id name } }\"}";
        String catRes = mockMvc.perform(post("/apis/graphql")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(createCat))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.createCategory.name", is("Phụ kiện")))
                .andReturn().getResponse().getContentAsString();
        String catId = JsonPath.read(catRes, "$.data.createCategory.id");

        // 2. Search + Paginate Category
        String searchCat = "{\"query\":\"{ categories(keyword: \\\"Phụ\\\", page: 0, size: 5) { content { id name } totalElements totalPages } }\"}";
        mockMvc.perform(post("/apis/graphql")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(searchCat))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.categories.totalElements", is(1)))
                .andExpect(jsonPath("$.data.categories.content[0].name", is("Phụ kiện")));

        // 3. Update Category
        String updateCat = "{\"query\":\"mutation { updateCategory(id: \\\"" + catId + "\\\", input: { name: \\\"Phụ kiện Tech\\\", images: \\\"pk2.jpg\\\" }) { id name } }\"}";
        mockMvc.perform(post("/apis/graphql")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(updateCat))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.updateCategory.name", is("Phụ kiện Tech")));

        // 4. Create Product under new Category
        String createProd = "{\"query\":\"mutation { createProduct(input: { title: \\\"Tai nghe Sony\\\", quantity: 10, description: \\\"Chống ồn\\\", price: 2500000, images: \\\"sony.jpg\\\", categoryId: \\\"" + catId + "\\\" }) { id title price category { name } } }\"}";
        String prodRes = mockMvc.perform(post("/apis/graphql")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(createProd))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.createProduct.id", notNullValue()))
                .andExpect(jsonPath("$.data.createProduct.category.name", is("Phụ kiện Tech")))
                .andReturn().getResponse().getContentAsString();
        String prodId = JsonPath.read(prodRes, "$.data.createProduct.id");

        // 5. Search + Paginate Product
        String searchProd = "{\"query\":\"{ products(keyword: \\\"Sony\\\", page: 0, size: 3) { content { id title price } totalElements totalPages } }\"}";
        mockMvc.perform(post("/apis/graphql")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(searchProd))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.products.totalElements", is(1)))
                .andExpect(jsonPath("$.data.products.content[0].title", is("Tai nghe Sony")));

        // 6. Update Product
        String updateProd = "{\"query\":\"mutation { updateProduct(id: \\\"" + prodId + "\\\", input: { title: \\\"Tai nghe Sony XM5\\\", quantity: 7, description: \\\"Bản mới\\\", price: 6900000, images: \\\"xm5.jpg\\\", categoryId: \\\"" + catId + "\\\" }) { id title price } }\"}";
        mockMvc.perform(post("/apis/graphql")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(updateProd))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.updateProduct.title", is("Tai nghe Sony XM5")));

        // 7. Delete Product and verify it is actually gone from DB (not resurrected by cascade)
        String deleteProd = "{\"query\":\"mutation { deleteProduct(id: \\\"" + prodId + "\\\") }\"}";
        mockMvc.perform(post("/apis/graphql")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(deleteProd))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.deleteProduct", is(true)));

        String checkProdGone = "{\"query\":\"{ productById(id: \\\"" + prodId + "\\\") { id title } }\"}";
        mockMvc.perform(post("/apis/graphql")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(checkProdGone))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.productById").doesNotExist());

        // 8. Delete Category and verify it is gone
        String deleteCat = "{\"query\":\"mutation { deleteCategory(id: \\\"" + catId + "\\\") }\"}";
        mockMvc.perform(post("/apis/graphql")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(deleteCat))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.deleteCategory", is(true)));

        String checkCatGone = "{\"query\":\"{ categoryById(id: \\\"" + catId + "\\\") { id name } }\"}";
        mockMvc.perform(post("/apis/graphql")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(checkCatGone))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.categoryById").doesNotExist());
    }
}
