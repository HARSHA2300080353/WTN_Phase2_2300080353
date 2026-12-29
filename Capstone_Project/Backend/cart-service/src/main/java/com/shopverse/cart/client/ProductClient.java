package com.shopverse.cart.client;

import com.shopverse.cart.dto.ProductInfo;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestClientResponseException;
import org.springframework.web.server.ResponseStatusException;

@Component
public class ProductClient {

    private final RestClient restClient;

    public ProductClient(
            @Value("${product.service.url}") String productServiceUrl) {

        SimpleClientHttpRequestFactory factory = new SimpleClientHttpRequestFactory();

        factory.setConnectTimeout(3000);
        factory.setReadTimeout(5000);

        this.restClient = RestClient.builder()
                .baseUrl(productServiceUrl)
                .requestFactory(factory)
                .build();
    }

    public ProductInfo getProduct(Long productId) {

        try {

            ProductInfo product = restClient.get()
                    .uri("/api/products/{id}", productId)
                    .retrieve()
                    .body(ProductInfo.class);

            if (product == null
                    || !productId.equals(product.id())
                    || !product.active()) {

                throw new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Product not found or inactive");
            }

            if (product.price() == null
                    || product.price().signum() <= 0
                    || product.name() == null) {

                throw new ResponseStatusException(
                        HttpStatus.SERVICE_UNAVAILABLE,
                        "Invalid product information");
            }

            return product;

        } catch (RestClientResponseException ex) {

            if (ex.getStatusCode().value() == 404) {

                throw new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Product not found or inactive");
            }

            throw new ResponseStatusException(
                    HttpStatus.SERVICE_UNAVAILABLE,
                    "Product Service is unavailable");

        } catch (RestClientException ex) {

            throw new ResponseStatusException(
                    HttpStatus.SERVICE_UNAVAILABLE,
                    "Unable to communicate with Product Service");
        }
    }
}