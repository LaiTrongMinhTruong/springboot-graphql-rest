package vn.iotstar.controller;

import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import jakarta.validation.Valid;
import vn.iotstar.entity.Product;
import vn.iotstar.service.ProductService;

@RestController
@RequestMapping("api")
public class ProductRestApiController {

    @Autowired
    private ProductService productService;

    @GetMapping("/product")
    public ResponseEntity<List<Product>> listAll() {
        List<Product> list = productService.findAll();
        if (list.isEmpty()) {
            return new ResponseEntity<>(HttpStatus.NO_CONTENT);
        }
        return new ResponseEntity<>(list, HttpStatus.OK);
    }

    @GetMapping("/product/{id}")
    public ResponseEntity<Product> find(@PathVariable long id) {
        Optional<Product> pro = productService.findById(id);
        if (pro.isEmpty()) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(pro.get());
    }

    @PostMapping("/product")
    public ResponseEntity<Product> save(@Valid @RequestBody Product product) {
        return ResponseEntity.status(HttpStatus.CREATED).body(productService.save(product));
    }

    @PutMapping("/product/{id}")
    public ResponseEntity<Product> update(@PathVariable Long id, @Valid @RequestBody Product proForm) {
        Optional<Product> existingOpt = productService.findById(id);
        if (existingOpt.isEmpty()) {
            return ResponseEntity.notFound().build();
        }
        Product existing = existingOpt.get();
        existing.setTitle(proForm.getTitle());
        existing.setDescription(proForm.getDescription());
        existing.setImages(proForm.getImages());
        existing.setAmount(proForm.getAmount());
        Product updated = productService.save(existing);
        return ResponseEntity.ok(updated);
    }

    @DeleteMapping("/product/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        if (productService.findById(id).isEmpty()) {
            return ResponseEntity.notFound().build();
        }
        productService.deleteById(id);
        return ResponseEntity.noContent().build();
    }
}
