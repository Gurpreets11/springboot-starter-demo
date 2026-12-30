package com.gurpreet.demo.product.service;
import com.gurpreet.demo.product.dto.*;
import com.gurpreet.demo.product.entity.Product;
import com.gurpreet.demo.product.repository.ProductRepository;
import com.gurpreet.starter.exception.*;
import com.gurpreet.starter.response.PageResponse;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.*;
@Service
@Transactional(readOnly=true)
public class ProductService {
    private final ProductRepository products;
    public ProductService(ProductRepository products){this.products=products;}
    @Transactional public ProductResponse create(ProductRequest r){
        return save(new Product(r.sku().toUpperCase(Locale.ROOT),r.name().strip(),r.price(),r.stock()));
    }
    public ProductResponse get(long id){return ProductResponse.from(find(id));}
    @Transactional public ProductResponse update(long id,ProductRequest r){
        Product p=find(id); p.update(r.sku().toUpperCase(Locale.ROOT),r.name().strip(),r.price(),r.stock()); return save(p);
    }
    @Transactional public void delete(long id){products.delete(find(id));}
    public PageResponse<ProductResponse> list(int page,int size,String search,String sort,String direction){
        if(page<0 || size<1 || size>100) throw new BadRequestException("Invalid page or size (1-100)");
        if(!Set.of("id","sku","name","price","stock").contains(sort)) throw new BadRequestException("Invalid sort field");
        if(!"asc".equalsIgnoreCase(direction) && !"desc".equalsIgnoreCase(direction)) throw new BadRequestException("Invalid sort direction");
        if(search.length()>120) throw new BadRequestException("Search too long");
        Sort order=Sort.by(Sort.Direction.fromString(direction),sort);
        if(!sort.equals("id")) order=order.and(Sort.by("id"));
        var pageable=PageRequest.of(page,size,order);
        var result=search.isBlank()?products.findAll(pageable):products.findByNameContainingIgnoreCaseOrSkuContainingIgnoreCase(search.strip(),search.strip(),pageable);
        return PageResponse.from(result.map(ProductResponse::from));
    }
    private Product find(long id){return products.findById(id).orElseThrow(()->new ResourceNotFoundException("Product","id",id));}
    private ProductResponse save(Product p){
        try{return ProductResponse.from(products.saveAndFlush(p));}
        catch(DataIntegrityViolationException ex){
            for(Throwable cause=ex;cause!=null;cause=cause.getCause())
                if(cause instanceof java.sql.SQLException sql && "23505".equals(sql.getSQLState())) throw new DuplicateResourceException("SKU already exists");
            throw ex;
        }
    }
}
