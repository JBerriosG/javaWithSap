package com.example.javasap.dto;

import com.example.javasap.dto.xml.CustomerUpsertResponse;

public record SapSoapResult(
        String urlInvocada,
        String rawSoapRequest,
        String rawSoapResponse,
        CustomerUpsertResponse response
) {
}
