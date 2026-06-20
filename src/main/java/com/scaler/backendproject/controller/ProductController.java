package com.scaler.backendproject.controller;

import com.scaler.backendproject.dto.ErrorDTO;
import com.scaler.backendproject.exceptions.ProductNotFoundException;
import com.scaler.backendproject.models.Product;
import com.scaler.backendproject.service.ProductService;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
public class ProductController {

    private final ProductService productService;

    //Added Qualifier Annotation to differentiate between which class we want to choose
    //FakeStoreProductService or selfProductService

    // To check redis functionality, change the Qualifier to "fakeStoreProductService"
    // Have to implement redis for selfProductService
    public ProductController(@Qualifier("selfProductService") ProductService productService) {
        this.productService = productService;
    }

    // Create method
    @PostMapping("/product")
    public ResponseEntity<Product> createProduct(@RequestBody Product product) {
        //Creating new object of Product to pass the object in response entity
        Product newCreatedProduct = productService.createProduct(product.getId(),
                product.getTitle(), product.getDescription(),
                product.getPrice(), product.getCategory().getTitle(),
                product.getImageUrl());

        //Local variable 'productResponseEntity' is redundant
        return new ResponseEntity<>(
                newCreatedProduct,
                HttpStatus.CREATED
        );
    }

    // Get by ID method
    @GetMapping("/product/{id}")
    public ResponseEntity<Product> getProductById(@PathVariable("id") Long id) throws ProductNotFoundException {
        System.out.println("Starting the getSingleProduct API here");
        Product p = productService.getSingleProduct(id);
        System.out.println("Ending the API here");

        //First argument is the data we want to pass
        //Next is the HttpStatus Class code
        //Local variable 'productResponseEntity' is redundant

        return new ResponseEntity<>(
                p,              //First argument is the data we want to pass
                HttpStatus.OK   //Next is the HttpStatus Class code
        );
    }

    // Get method
    // Pagination and sorting
    @GetMapping("/products")
    public ResponseEntity<Page<Product>> getAllProducts(
            @RequestParam("pageNumber") int pageNumber,
            @RequestParam("pageSize") int pageSize,
            @RequestParam("fieldName") String fieldName
    ) {
        Page<Product> productList = null;
        try {
            productList = productService.getAllProducts(pageNumber, pageSize, fieldName);
        } catch (ProductNotFoundException e) {
            throw new RuntimeException(e);
        }

        return new ResponseEntity<>(
                productList,
                HttpStatus.OK
        );
    }

    // Update method
    @PutMapping("/product/{id}")
    public ResponseEntity<Product> updateProduct(@PathVariable("id") Long id, @RequestBody Product product) throws ProductNotFoundException {
        Product updatedProduct = productService.updateProduct(id,
                product.getTitle(), product.getDescription(),
                product.getPrice(), product.getCategory(),
                product.getImageUrl());

        //Local variable 'updatedProductResponseEntity' was redundant
        return new ResponseEntity<>(
                updatedProduct,
                HttpStatus.OK
        );
    }

    // Delete method
    @DeleteMapping("/product/{id}")
    public ResponseEntity<Product> deleteProduct(@PathVariable("id") Long id) throws ProductNotFoundException {
        System.out.println("Starting the delete API");
        Product deletedProduct = productService.deleteProduct(id);
        System.out.println("Ending the delete API");


        return new ResponseEntity<>(
                deletedProduct,
                HttpStatus.ACCEPTED
                //The HTTP status code 202 "Accepted"
                //indicates that a request has been accepted for processing,
                //but the processing has not been completed
        );
    }

    //This method will be invoked whenever there will be a
    //ProductNotFoundException in the call trace
    @ExceptionHandler(ProductNotFoundException.class)
    public ResponseEntity<ErrorDTO> handleProductNotFoundException(Exception e) {
        ErrorDTO errorDTO = new ErrorDTO();
        errorDTO.setMessage(e.getMessage());

        //Local variable 'errorResponseEntity' is redundant
        return new ResponseEntity<>(
                errorDTO,
                HttpStatus.NOT_FOUND
        );
    }
}
