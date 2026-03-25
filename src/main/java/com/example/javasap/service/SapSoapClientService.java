package com.example.javasap.service;

import com.example.javasap.dto.SapSoapRequest;
import com.example.javasap.dto.SapSoapResult;
import com.example.javasap.dto.xml.CustomerUpsertResponse;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.dataformat.xml.XmlMapper;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.client.RestTemplate;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.Node;

import javax.xml.parsers.DocumentBuilderFactory;
import java.io.ByteArrayInputStream;
import java.nio.charset.StandardCharsets;

@Service
public class SapSoapClientService {

    private static final String SOAP_ENVELOPE_NS = "http://schemas.xmlsoap.org/soap/envelope/";

    private final RestTemplate restTemplate;
    private final XmlMapper xmlMapper;

    public SapSoapClientService(RestTemplate restTemplate, XmlMapper xmlMapper) {
        this.restTemplate = restTemplate;
        this.xmlMapper = xmlMapper;
    }

    public SapSoapResult send(SapSoapRequest request) {
        String payloadXml = serializePayload(request);
        String soapRequest = buildSoapEnvelope(payloadXml);

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.TEXT_XML);
        if (StringUtils.hasText(request.soapAction())) {
            headers.add("SOAPAction", request.soapAction());
        }

        String targetUrl = buildTargetUrl(request.endpoint(), request.odataServicePath());
        HttpEntity<String> entity = new HttpEntity<>(soapRequest, headers);
        String soapResponse = restTemplate.postForObject(targetUrl, entity, String.class);

        CustomerUpsertResponse mappedResponse = parseSoapBody(soapResponse);
        return new SapSoapResult(targetUrl, soapRequest, soapResponse, mappedResponse);
    }

    private String serializePayload(SapSoapRequest request) {
        try {
            return xmlMapper.writeValueAsString(request.payload());
        } catch (JsonProcessingException e) {
            throw new IllegalArgumentException("No fue posible convertir el request a XML", e);
        }
    }

    private CustomerUpsertResponse parseSoapBody(String soapResponse) {
        if (!StringUtils.hasText(soapResponse)) {
            return null;
        }

        try {
            DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
            factory.setNamespaceAware(true);

            Document document = factory.newDocumentBuilder()
                    .parse(new ByteArrayInputStream(soapResponse.getBytes(StandardCharsets.UTF_8)));

            Node bodyNode = document.getElementsByTagNameNS(SOAP_ENVELOPE_NS, "Body").item(0);
            if (bodyNode == null || !bodyNode.hasChildNodes()) {
                return null;
            }

            Element payload = firstElementChild(bodyNode);
            if (payload == null) {
                return null;
            }

            String payloadXml = xmlMapper.writeValueAsString(payload);
            return xmlMapper.readValue(payloadXml, CustomerUpsertResponse.class);
        } catch (Exception e) {
            throw new IllegalStateException("No fue posible mapear el response SOAP", e);
        }
    }

    private Element firstElementChild(Node parent) {
        Node child = parent.getFirstChild();
        while (child != null) {
            if (child.getNodeType() == Node.ELEMENT_NODE) {
                return (Element) child;
            }
            child = child.getNextSibling();
        }
        return null;
    }

    private String buildSoapEnvelope(String payloadXml) {
        return """
                <soapenv:Envelope xmlns:soapenv=\"http://schemas.xmlsoap.org/soap/envelope/\">
                    <soapenv:Header/>
                    <soapenv:Body>
                        %s
                    </soapenv:Body>
                </soapenv:Envelope>
                """.formatted(payloadXml);
    }

    private String buildTargetUrl(String endpoint, String odataServicePath) {
        if (!StringUtils.hasText(odataServicePath)) {
            return endpoint;
        }

        String base = endpoint.endsWith("/") ? endpoint.substring(0, endpoint.length() - 1) : endpoint;
        String path = odataServicePath.startsWith("/") ? odataServicePath : "/" + odataServicePath;
        return base + path;
    }
}
