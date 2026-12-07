package vn.iotstar.service;

import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import vn.iotstar.entity.Account;
import vn.iotstar.entity.Product;
import vn.iotstar.model.ProductModel;
import vn.iotstar.repository.AccountRepository;
import vn.iotstar.repository.ProductRepository;

@Service
public class ProductService {

    @Autowired
    private ProductRepository productRepository;

    @Autowired
    private AccountRepository accountRepository;

    public List<Product> findAll() {
        return productRepository.findAll();
    }

    public Optional<Product> findById(Long id) {
        return productRepository.findById(id);
    }

    public Product save(Product product) {
        return productRepository.save(product);
    }

    public Product createProduct(ProductModel model) {
        Account account = accountRepository.findById(model.getAccountId())
                .orElseThrow(() -> new IllegalArgumentException("Account not found with id: " + model.getAccountId()));
        Product product = new Product();
        product.setTitle(model.getTitle());
        product.setDescription(model.getDescription());
        product.setImages(model.getImages());
        product.setAmount(model.getAmount());
        product.setAccount(account);
        return productRepository.save(product);
    }

    public Product updateProduct(ProductModel model) {
        if (model.getId() == null) {
            throw new IllegalArgumentException("Product id is required for update");
        }
        Product existing = productRepository.findById(model.getId())
                .orElseThrow(() -> new IllegalArgumentException("Product not found with id: " + model.getId()));
        existing.setTitle(model.getTitle());
        existing.setDescription(model.getDescription());
        existing.setImages(model.getImages());
        existing.setAmount(model.getAmount());
        if (model.getAccountId() != null) {
            Account account = accountRepository.findById(model.getAccountId())
                    .orElseThrow(() -> new IllegalArgumentException("Account not found with id: " + model.getAccountId()));
            existing.setAccount(account);
        }
        return productRepository.save(existing);
    }

    public Product deleteProductById(Long id) {
        Product existing = productRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Product not found with id: " + id));
        productRepository.delete(existing);
        return existing;
    }

    public void deleteById(Long id) {
        productRepository.deleteById(id);
    }
}
