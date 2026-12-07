package vn.iotstar.service;

import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import vn.iotstar.entity.Category;
import vn.iotstar.entity.Product;
import vn.iotstar.model.ProductModel;
import vn.iotstar.repository.CategoryRepository;
import vn.iotstar.repository.ProductRepository;

@Service
public class ProductService {

    @Autowired
    private ProductRepository productRepository;

    @Autowired
    private CategoryRepository categoryRepository;

    public List<Product> findAllOrderByPriceAsc() {
        return productRepository.findAllByOrderByPriceAsc();
    }

    public List<Product> findByCategoryId(Long categoryId) {
        return productRepository.findByCategoryIdOrderByPriceAsc(categoryId);
    }

    public Page<Product> search(String keyword, int page, int size) {
        int safePage = Math.max(page, 0);
        int safeSize = size > 0 ? size : 5;
        Pageable pageable = PageRequest.of(safePage, safeSize, Sort.by(Sort.Direction.ASC, "price"));
        if (StringUtils.hasText(keyword)) {
            return productRepository.findByTitleContainingIgnoreCase(keyword.trim(), pageable);
        }
        return productRepository.findAll(pageable);
    }

    public Optional<Product> findById(Long id) {
        return productRepository.findById(id);
    }

    public Product create(ProductModel input) {
        Category category = categoryRepository.findById(input.getCategoryId())
                .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy Category với id = " + input.getCategoryId()));
        Product product = new Product();
        product.setTitle(input.getTitle());
        product.setQuantity(input.getQuantity() != null ? input.getQuantity() : 0);
        product.setDescription(input.getDescription());
        product.setPrice(input.getPrice() != null ? input.getPrice() : 0.0);
        product.setImages(input.getImages());
        product.setCategory(category);
        return productRepository.save(product);
    }

    public Product update(Long id, ProductModel input) {
        Product existing = productRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy Product với id = " + id));
        Category category = categoryRepository.findById(input.getCategoryId())
                .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy Category với id = " + input.getCategoryId()));
        existing.setTitle(input.getTitle());
        existing.setQuantity(input.getQuantity() != null ? input.getQuantity() : 0);
        existing.setDescription(input.getDescription());
        existing.setPrice(input.getPrice() != null ? input.getPrice() : 0.0);
        existing.setImages(input.getImages());
        existing.setCategory(category);
        return productRepository.save(existing);
    }

    @Transactional
    public boolean delete(Long id) {
        Optional<Product> opt = productRepository.findById(id);
        if (opt.isEmpty()) {
            return false;
        }
        Product product = opt.get();
        if (product.getCategory() != null) {
            Category category = product.getCategory();
            if (category.getProducts() != null) {
                category.getProducts().removeIf(p -> id.equals(p.getId()));
            }
            product.setCategory(null);
        }
        productRepository.delete(product);
        productRepository.flush();
        return true;
    }
}
