package com.example.javasap.controller;

import com.example.javasap.dto.SapSoapRequest;
import com.example.javasap.dto.SapSoapResult;
import com.example.javasap.dto.xml.CustomerUpsertRequest;
import com.example.javasap.service.SapSoapClientService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/sap")
public class SapSoapController {

    private final SapSoapClientService soapClientService;

    public SapSoapController(SapSoapClientService soapClientService) {
        this.soapClientService = soapClientService;
    }

    @PostMapping("/soap/send")
    @ResponseStatus(HttpStatus.OK)
    public SapSoapResult send(@Valid @RequestBody SapSoapRequest request) {
        return soapClientService.send(request);
    }

    @GetMapping("/soap/sample-request")
    public SapSoapRequest sampleRequest() {
        return new SapSoapRequest(
                "https://sap.example.com",
                "/sap/opu/odata/sap/Z_CUSTOMER_SRV",
                "urn:UpsertCustomer",
                new CustomerUpsertRequest("C-100", "Juan Pérez", "juan.perez@email.com")
        );
    }
}
