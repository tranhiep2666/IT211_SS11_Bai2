package com.example.it211_ss11_bai2;

import org.testng.annotations.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class ProductServiceTest {

    @Mock
    private ProductService.ProductRepository productRepository;

    @InjectMocks
    private ProductService productService;

    @Test
    void shouldAddStockSuccessfully() {
        ProductService.Product product = new ProductService.Product("P001", 10);

        when(productRepository.findById("P001"))
                .thenReturn(Optional.of(product));

        int result = productService.updateStock("P001", 5);

        assertThat(result).isEqualTo(15);
        assertThat(product.getStockQuantity()).isEqualTo(15);

        verify(productRepository).save(product);
    }

    @Test
    void shouldSubtractStockSuccessfully() {
        ProductService.Product product = new ProductService.Product("P001", 10);

        when(productRepository.findById("P001"))
                .thenReturn(Optional.of(product));

        int result = productService.updateStock("P001", -4);

        assertThat(result).isEqualTo(6);
        assertThat(product.getStockQuantity()).isEqualTo(6);

        verify(productRepository).save(product);
    }

    @Test
    void shouldThrowExceptionWhenStockWouldBecomeNegative() {
        ProductService.Product product = new ProductService.Product("P001", 5);

        when(productRepository.findById("P001"))
                .thenReturn(Optional.of(product));

        assertThatThrownBy(() ->
                productService.updateStock("P001", -10))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("negative");

        verify(productRepository, never()).save(any());
    }

    @Test
    void shouldThrowExceptionWhenProductDoesNotExist() {

        when(productRepository.findById("INVALID"))
                .thenReturn(Optional.empty());

        assertThatThrownBy(() ->
                productService.updateStock("INVALID", 5))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Product not found");

        verify(productRepository, never()).save(any());
    }

    @Test
    void shouldCallSaveAfterUpdatingStock() {
        ProductService.Product product = spy(new ProductService.Product("P001", 20));

        when(productRepository.findById("P001"))
                .thenReturn(Optional.of(product));

        productService.updateStock("P001", 10);

        verify(productRepository, times(1)).save(product);
    }
}
