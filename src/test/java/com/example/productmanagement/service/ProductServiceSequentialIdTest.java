package com.example.productmanagement.service;

import com.example.productmanagement.dto.ProductDTO;
import com.example.productmanagement.entity.Product;
import com.example.productmanagement.repository.ProductRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

@SpringBootTest(properties = {
        "spring.datasource.url=jdbc:h2:mem:seqidtest;DB_CLOSE_DELAY=-1",
        "spring.datasource.driver-class-name=org.h2.Driver",
        "spring.datasource.username=sa",
        "spring.datasource.password=",
        "spring.sql.init.mode=never"
})
class ProductServiceSequentialIdTest {

    @Autowired
    private ProductService productService;

    @Autowired
    private ProductRepository productRepository;

    @BeforeEach
    void setUp() {
        productRepository.deleteAll();
    }

    @Test
    void addAndDeleteMaintainSequentialProductIdsWithoutGaps() {
        ProductDTO p1 = productService.add(ProductDTO.builder()
                .productName("Alpha Item")
                .category("Electronics")
                .price(new BigDecimal("100.00"))
                .quantity(10)
                .build());
        ProductDTO p2 = productService.add(ProductDTO.builder()
                .productName("Beta Item")
                .category("Electronics")
                .price(new BigDecimal("200.00"))
                .quantity(20)
                .build());
        ProductDTO p3 = productService.add(ProductDTO.builder()
                .productName("Gamma Item")
                .category("Furniture")
                .price(new BigDecimal("300.00"))
                .quantity(5)
                .build());

        assertEquals(1, p1.getProductId());
        assertEquals("01", p1.getFormattedProductId());
        assertEquals(2, p2.getProductId());
        assertEquals("02", p2.getFormattedProductId());
        assertEquals(3, p3.getProductId());
        assertEquals("03", p3.getFormattedProductId());

        // Delete middle item (ID 2) -> remaining should resequence to 01, 02
        productService.delete(2);

        List<ProductDTO> afterDelete = productService.getAll();
        assertEquals(2, afterDelete.size());
        assertEquals(1, afterDelete.get(0).getProductId());
        assertEquals("Alpha Item", afterDelete.get(0).getProductName());
        assertEquals(2, afterDelete.get(1).getProductId());
        assertEquals("Gamma Item", afterDelete.get(1).getProductName());

        // Add another item -> should get ID 3 ("03")
        ProductDTO p4 = productService.add(ProductDTO.builder()
                .productName("Delta Item")
                .category("Clothing")
                .price(new BigDecimal("400.00"))
                .quantity(12)
                .build());
        assertEquals(3, p4.getProductId());
        assertEquals("03", p4.getFormattedProductId());
    }

    @Test
    void resequenceFixesExistingGapsSuchAsId34() {
        productRepository.save(Product.builder()
                .productId(1)
                .productName("First Item")
                .category("Electronics")
                .price(new BigDecimal("100.00"))
                .quantity(10)
                .build());
        productRepository.save(Product.builder()
                .productId(34)
                .productName("Shirt")
                .category("Clothing")
                .price(new BigDecimal("500.00"))
                .quantity(25)
                .build());

        productService.resequenceProductIds();

        List<ProductDTO> products = productService.getAll();
        assertEquals(2, products.size());
        assertEquals(1, products.get(0).getProductId());
        assertEquals("01", products.get(0).getFormattedProductId());
        assertEquals(2, products.get(1).getProductId());
        assertEquals("02", products.get(1).getFormattedProductId());
        assertEquals("Shirt", products.get(1).getProductName());
    }
}
