package com.shopverse.order.client;

import com.shopverse.order.dto.AddressInfo;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientResponseException;
import org.springframework.web.server.ResponseStatusException;

import java.util.Arrays;

@Component
public class UserClient {

    private final RestClient restClient;

    public UserClient(
            @Value("${user.service.url}") String baseUrl) {

        SimpleClientHttpRequestFactory factory = new SimpleClientHttpRequestFactory();

        factory.setConnectTimeout(3000);
        factory.setReadTimeout(5000);

        this.restClient = RestClient.builder()
                .baseUrl(baseUrl)
                .requestFactory(factory)
                .build();
    }

    public AddressInfo getAddress(
            Long userId,
            Long addressId,
            String authorizationHeader) {

        try {

            AddressInfo[] addresses = restClient.get()
                    .uri("/api/users/addresses")
                    .header("Authorization", authorizationHeader)
                    .retrieve()
                    .body(AddressInfo[].class);

            if (addresses == null) {

                throw new ResponseStatusException(
                        HttpStatus.SERVICE_UNAVAILABLE,
                        "Invalid address response");
            }

            return Arrays.stream(addresses)
                    .filter(address -> addressId.equals(address.id())
                            && userId.equals(address.userId()))
                    .findFirst()
                    .orElseThrow(() -> new ResponseStatusException(
                            HttpStatus.NOT_FOUND,
                            "Shipping address not found"));

        } catch (RestClientResponseException ex) {

            int status = ex.getStatusCode().value();

            if (status == 401 || status == 403) {

                throw new ResponseStatusException(
                        HttpStatus.UNAUTHORIZED,
                        "Invalid customer authentication");
            }

            if (status == 404) {

                throw new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Customer profile or address not found");
            }

            throw new ResponseStatusException(
                    HttpStatus.SERVICE_UNAVAILABLE,
                    "User Service unavailable");

        } catch (ResponseStatusException ex) {

            throw ex;

        } catch (Exception ex) {

            throw new ResponseStatusException(
                    HttpStatus.SERVICE_UNAVAILABLE,
                    "User Service unavailable");
        }
    }
}