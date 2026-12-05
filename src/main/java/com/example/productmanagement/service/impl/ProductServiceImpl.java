package com.example.productmanagement.service.impl;

import com.example.productmanagement.dto.ProductDTO;
import com.example.productmanagement.entity.Product;
import com.example.productmanagement.exception.InvalidProductException;
import com.example.productmanagement.exception.ProductNotFoundException;
import com.example.productmanagement.mapper.ProductMapper;
import com.example.productmanagement.repository.ProductRepository;
import com.example.productmanagement.service.ProductService;
import jakarta.persistence.EntityManager;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ProductServiceImpl implements ProductService {

    private final ProductRepository productRepository;
    private final EntityManager entityManager;

    @Override
    @Transactional
    public ProductDTO add(ProductDTO productDTO) {
        validateProduct(productDTO);
        normalizeTextFields(productDTO);

        resequenceProductIds();
        Integer maxId = productRepository.findMaxProductId();
        int nextId = (maxId != null ? maxId : 0) + 1;

        Product product = ProductMapper.toEntity(productDTO);
        product.setProductId(nextId);
        Product savedProduct = productRepository.save(product);

        checkLowStockWarning(savedProduct);
        return ProductMapper.toDTO(savedProduct);
    }

    @Override
    public List<ProductDTO> getAll() {
        return productRepository.findAllByOrderByProductIdAsc()
                .stream()
                .map(ProductMapper::toDTO)
                .toList();
    }

    @Override
    public ProductDTO getById(Integer id) {
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new ProductNotFoundException(id));
        checkLowStockWarning(product);
        return ProductMapper.toDTO(product);
    }

    @Override
    @Transactional
    public ProductDTO update(Integer id, ProductDTO productDTO) {
        validateProduct(productDTO);
        normalizeTextFields(productDTO);

        Product existingProduct = productRepository.findById(id)
                .orElseThrow(() -> new ProductNotFoundException(id));

        existingProduct.setProductName(productDTO.getProductName());
        existingProduct.setCategory(productDTO.getCategory());
        existingProduct.setPrice(productDTO.getPrice());
        existingProduct.setQuantity(productDTO.getQuantity());

        Product updatedProduct = productRepository.save(existingProduct);
        checkLowStockWarning(updatedProduct);
        return ProductMapper.toDTO(updatedProduct);
    }

    @Override
    @Transactional
    public void delete(Integer id) {
        if (!productRepository.existsById(id)) {
            throw new ProductNotFoundException(id);
        }
        productRepository.deleteById(id);
        resequenceProductIds();
    }

    @Override
    @Transactional
    public void resequenceProductIds() {
        entityManager.flush();
        entityManager.clear();
        List<Product> products = productRepository.findAllByOrderByProductIdAsc();
        for (int i = 0; i < products.size(); i++) {
            int expectedId = i + 1;
            Integer currentId = products.get(i).getProductId();
            if (currentId == null || currentId != expectedId) {
                productRepository.updateProductId(currentId, expectedId);
            }
        }
        entityManager.flush();
        entityManager.clear();
    }

    @Override
    public List<ProductDTO> getByMinPrice(BigDecimal minPrice) {
        if (minPrice == null || minPrice.compareTo(BigDecimal.ZERO) < 0) {
            throw new InvalidProductException("Minimum price must be greater than or equal to ₹0.00");
        }
        return productRepository.findByPriceGreaterThanEqualOrderByProductIdAsc(minPrice)
                .stream()
                .map(ProductMapper::toDTO)
                .toList();
    }

    @Override
    public List<ProductDTO> getByCategory(String category) {
        if (category == null || category.trim().isEmpty()) {
            throw new InvalidProductException("Category must not be blank");
        }
        return productRepository.findByCategoryIgnoreCaseOrderByProductIdAsc(category)
                .stream()
                .map(ProductMapper::toDTO)
                .toList();
    }

    @Override
    public List<ProductDTO> getTopStock(int limit) {
        if (limit <= 0) {
            throw new InvalidProductException("Limit must be greater than 0");
        }
        return productRepository.findByOrderByQuantityDesc(PageRequest.of(0, limit))
                .stream()
                .map(ProductMapper::toDTO)
                .toList();
    }

    @Override
    public boolean isLowStock(Integer id) {
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new ProductNotFoundException(id));
        return product.getQuantity() != null && product.getQuantity() < LOW_STOCK_THRESHOLD;
    }

    private void validateProduct(ProductDTO productDTO) {
        if (productDTO == null) {
            throw new InvalidProductException("Product cannot be null");
        }
        if (productDTO.getPrice() == null || productDTO.getPrice().compareTo(BigDecimal.ZERO) <= 0) {
            throw new InvalidProductException("Price must be greater than ₹0.00");
        }
        if (productDTO.getQuantity() == null || productDTO.getQuantity() < 0) {
            throw new InvalidProductException("Quantity must be greater than or equal to 0");
        }
    }


    private void normalizeTextFields(ProductDTO productDTO) {
        productDTO.setProductName(productDTO.getProductName().trim().replaceAll("\\s+", " "));
        productDTO.setCategory(productDTO.getCategory().trim().replaceAll("\\s+", " "));
    }

    private void checkLowStockWarning(Product product) {
        if (product.getQuantity() != null && product.getQuantity() < LOW_STOCK_THRESHOLD) {
            String formattedId = product.getProductId() != null
                    ? String.format("%02d", product.getProductId())
                    : "N/A";
            log.warn("Low stock alert for Product ID {}: '{}' has only {} unit(s) remaining (threshold: {})",
                    formattedId, product.getProductName(), product.getQuantity(), LOW_STOCK_THRESHOLD);
        }
    }
}
