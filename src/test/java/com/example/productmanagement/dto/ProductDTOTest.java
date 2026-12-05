package com.example.productmanagement.dto;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

class ProductDTOTest {

    @Test
    void formattedProductIdZeroPadsSingleDigitIds() {
        ProductDTO dto = ProductDTO.builder().productId(1).build();
        assertEquals("01", dto.getFormattedProductId());

        ProductDTO nine = ProductDTO.builder().productId(9).build();
        assertEquals("09", nine.getFormattedProductId());
    }

    @Test
    void formattedProductIdPreservesMultiDigitIdsAndHandlesNull() {
        ProductDTO ten = ProductDTO.builder().productId(10).build();
        assertEquals("10", ten.getFormattedProductId());

        ProductDTO empty = new ProductDTO();
        assertNull(empty.getFormattedProductId());
    }
}
