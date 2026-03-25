package com.example.javasap.dto.xml;

import com.fasterxml.jackson.dataformat.xml.annotation.JacksonXmlProperty;
import jakarta.validation.constraints.NotBlank;

public record CustomerUpsertRequest(
        @JacksonXmlProperty(localName = "CustomerId")
        @NotBlank
        String customerId,

        @JacksonXmlProperty(localName = "Name")
        @NotBlank
        String name,

        @JacksonXmlProperty(localName = "Email")
        @NotBlank
        String email
) {
}
