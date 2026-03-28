package com.example.crud.service;

import com.example.crud.domain.address.Address;
import com.example.crud.domain.product.Product;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.Optional;

@Service
public class CepValidate {

    private final RestTemplate restTemplate;
    private final ObjectMapper objectMapper;

    public CepValidate(RestTemplate restTemplate, ObjectMapper objectMapper) {
        this.restTemplate = restTemplate;
        this.objectMapper = objectMapper;
    }

    public Boolean validateCep(String cep, Optional<Product> optionalProduct) {
        if (optionalProduct.isEmpty()) {
            return false;
        }
        if (cep == null || !cep.matches("\\d{8}")) return false;

        Product product = optionalProduct.get();

        String url = "https://viacep.com.br/ws/" + cep + "/json/";

        try {
            String response = restTemplate.getForObject(url, String.class);
            Address address = objectMapper.readValue(response, Address.class);

            String cityFromCep = address.getLocalidade();
            String distributionCenter = product.getDistribution_center();

            if (cityFromCep == null) return false;
            if (distributionCenter == null) return false;;
            return distributionCenter.equalsIgnoreCase(distributionCenter);

        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }
}
