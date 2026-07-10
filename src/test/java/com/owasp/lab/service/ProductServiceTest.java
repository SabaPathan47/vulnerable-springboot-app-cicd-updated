package com.owasp.lab.service;

import com.owasp.lab.model.Product;
import com.owasp.lab.repository.ProductRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ProductServiceTest {

    @Mock
    private ProductRepository productRepository;

    @InjectMocks
    private ProductService productService;

    @Test
    void findAll_returnsAllProducts() {
        Product p1 = new Product("Keyboard", "Mechanical", 49.99);
        Product p2 = new Product("Mouse", "Wireless", 19.99);
        when(productRepository.findAll()).thenReturn(List.of(p1, p2));

        List<Product> result = productService.findAll();

        assertThat(result).hasSize(2).containsExactly(p1, p2);
    }

    @Test
    void findAll_returnsEmptyList_whenNoProducts() {
        when(productRepository.findAll()).thenReturn(List.of());

        List<Product> result = productService.findAll();

        assertThat(result).isEmpty();
    }

    @Test
    void save_delegatesToRepositoryAndReturnsSavedProduct() {
        Product product = new Product("Monitor", "27-inch 4K", 299.99);
        when(productRepository.save(product)).thenReturn(product);

        Product result = productService.save(product);

        assertThat(result).isEqualTo(product);
        verify(productRepository, times(1)).save(product);
    }
}
