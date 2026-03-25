package com.example.javasap.dto;

import com.example.javasap.dto.xml.CustomerUpsertRequest;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record SapSoapRequest(
        @NotBlank String endpoint,
        String odataServicePath,
        String soapAction,
        @NotNull @Valid CustomerUpsertRequest payload
) {
}
