package com.gurpreet.demo.product.controller;
import com.gurpreet.demo.product.dto.*;
import com.gurpreet.demo.product.service.ProductService;
import com.gurpreet.starter.response.*;
import jakarta.validation.Valid;
import org.springframework.http.*;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
@RestController
@RequestMapping("/api/products")
@PreAuthorize("isAuthenticated()")
public class ProductController {
    private final ProductService products;
    public ProductController(ProductService products){this.products=products;}
    @PostMapping @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<BaseResponse<ProductResponse>> create(@Valid @RequestBody ProductRequest request){
        return ResponseEntity.status(HttpStatus.CREATED).body(BaseResponse.success(products.create(request),"Product created",201));
    }
    @GetMapping public BaseResponse<PageResponse<ProductResponse>> list(@RequestParam(defaultValue="0") int page,@RequestParam(defaultValue="20") int size,@RequestParam(defaultValue="") String search,@RequestParam(defaultValue="id") String sort,@RequestParam(defaultValue="asc") String direction){return BaseResponse.success(products.list(page,size,search,sort,direction));}
    @GetMapping("/{id}") public BaseResponse<ProductResponse> get(@PathVariable long id){return BaseResponse.success(products.get(id));}
    @PutMapping("/{id}") @PreAuthorize("hasRole('ADMIN')") public BaseResponse<ProductResponse> update(@PathVariable long id,@Valid @RequestBody ProductRequest request){return BaseResponse.success(products.update(id,request));}
    @DeleteMapping("/{id}") @PreAuthorize("hasRole('ADMIN')") public ResponseEntity<Void> delete(@PathVariable long id){products.delete(id);return ResponseEntity.noContent().build();}
}
