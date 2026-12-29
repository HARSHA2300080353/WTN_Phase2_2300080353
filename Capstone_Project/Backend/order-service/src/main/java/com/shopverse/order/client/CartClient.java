package com.shopverse.order.client;

import com.shopverse.order.dto.CartInfo;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientResponseException;
import org.springframework.web.server.ResponseStatusException;

@Component
public class CartClient {

    private final RestClient restClient;

    public CartClient(
            @Value("${cart.service.url}") String baseUrl) {

        SimpleClientHttpRequestFactory factory = new SimpleClientHttpRequestFactory();

        factory.setConnectTimeout(3000);
        factory.setReadTimeout(10000);

        this.restClient = RestClient.builder()
                .baseUrl(baseUrl)
                .requestFactory(factory)
                .build();
    }

    public CartInfo getCart(
            Long userId,
            String authorizationHeader) {

        try {

            CartInfo cart = restClient.get()
                    .uri("/api/cart")
                    .header("Authorization", authorizationHeader)
                    .retrieve()
                    .body(CartInfo.class);

            if (cart == null
                    || !userId.equals(cart.userId())
                    || cart.items() == null) {

                throw new ResponseStatusException(
                        HttpStatus.SERVICE_UNAVAILABLE,
                        "Invalid shopping cart response");
            }

            return cart;

        } catch (RestClientResponseException ex) {

            throw mapException(ex);

        } catch (ResponseStatusException ex) {

            throw ex;

        } catch (Exception ex) {

            throw new ResponseStatusException(
                    HttpStatus.SERVICE_UNAVAILABLE,
                    "Cart Service unavailable");
        }
    }

    public void clearCart(String authorizationHeader) {

        try {

            restClient.delete()
                    .uri("/api/cart/clear")
                    .header("Authorization", authorizationHeader)
                    .retrieve()
                    .toBodilessEntity();

        } catch (RestClientResponseException ex) {

            throw mapException(ex);

        } catch (Exception ex) {

            throw new ResponseStatusException(
                    HttpStatus.SERVICE_UNAVAILABLE,
                    "Unable to clear shopping cart");
        }
    }

    private ResponseStatusException mapException(
            RestClientResponseException ex) {

        int status = ex.getStatusCode().value();

        if (status == 401 || status == 403) {

            return new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED,
                    "Invalid customer authentication");
        }

        return new ResponseStatusException(
                HttpStatus.SERVICE_UNAVAILABLE,
                "Cart Service unavailable");
    }
}