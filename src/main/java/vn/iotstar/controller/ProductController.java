package vn.iotstar.controller;

import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.graphql.data.method.annotation.Argument;
import org.springframework.graphql.data.method.annotation.MutationMapping;
import org.springframework.graphql.data.method.annotation.QueryMapping;
import org.springframework.stereotype.Controller;

import vn.iotstar.entity.Product;
import vn.iotstar.model.ProductModel;
import vn.iotstar.service.ProductService;

@Controller
public class ProductController {

    @Autowired
    private ProductService productService;

    @QueryMapping
    public List<Product> products() {
        return productService.findAll();
    }

    @QueryMapping
    public Optional<Product> productById(@Argument Long id) {
        return productService.findById(id);
    }

    @MutationMapping
    public Product createProduct(@Argument ProductModel product) {
        return productService.createProduct(product);
    }

    @MutationMapping
    public Product updateProduct(@Argument ProductModel product) {
        return productService.updateProduct(product);
    }

    @MutationMapping
    public Product deleteProductById(@Argument Long id) {
        return productService.deleteProductById(id);
    }
}
