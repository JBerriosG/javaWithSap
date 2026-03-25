package com.example.javasap.dto.xml;

import com.fasterxml.jackson.dataformat.xml.annotation.JacksonXmlProperty;

public record CustomerUpsertResponse(
        @JacksonXmlProperty(localName = "Status")
        String status,

        @JacksonXmlProperty(localName = "Message")
        String message,

        @JacksonXmlProperty(localName = "SapDocumentNumber")
        String sapDocumentNumber
) {
}
