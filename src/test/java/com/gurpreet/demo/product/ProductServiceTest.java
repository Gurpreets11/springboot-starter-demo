package com.gurpreet.demo.product;
import com.gurpreet.demo.product.repository.ProductRepository;
import com.gurpreet.demo.product.service.ProductService;
import com.gurpreet.starter.exception.*;
import org.junit.jupiter.api.Test;
import static org.mockito.Mockito.*;
import static org.assertj.core.api.Assertions.*;
class ProductServiceTest {
    private final ProductRepository repository=mock(ProductRepository.class);
    private final ProductService service=new ProductService(repository);
    @Test void rejectsInvalidPage(){assertThatThrownBy(()->service.list(0,101,"","id","asc")).isInstanceOf(BadRequestException.class);verifyNoInteractions(repository);}
    @Test void rejectsInvalidSort(){assertThatThrownBy(()->service.list(0,10,"","unknown","asc")).isInstanceOf(BadRequestException.class);verifyNoInteractions(repository);}
    @Test void missingProduct(){when(repository.findById(1L)).thenReturn(java.util.Optional.empty());assertThatThrownBy(()->service.get(1)).isInstanceOf(ResourceNotFoundException.class);}
}
