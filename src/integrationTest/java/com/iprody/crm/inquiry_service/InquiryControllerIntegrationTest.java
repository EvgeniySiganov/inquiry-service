package com.iprody.crm.inquiry_service;

import com.github.tomakehurst.wiremock.client.WireMock;
import com.iprody.crm.inquiry_service.dto.inquiry.InquiryDtoResponse;
import com.iprody.crm.inquiry_service.model.inquiry.Status;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.MethodOrderer;
import org.junit.jupiter.api.Order;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;
import org.junit.jupiter.api.TestMethodOrder;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.reactive.AutoConfigureWebTestClient;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.reactive.server.WebTestClient;
import org.testcontainers.containers.GenericContainer;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.containers.KafkaContainer;
import org.testcontainers.utility.DockerImageName;

import static com.github.tomakehurst.wiremock.client.WireMock.aResponse;
import static com.github.tomakehurst.wiremock.client.WireMock.get;
import static com.github.tomakehurst.wiremock.client.WireMock.stubFor;
import static com.github.tomakehurst.wiremock.client.WireMock.urlPathMatching;

import static com.iprody.crm.inquiry_service.TestUtils.createValidInquiryCreationDtoRq;
import static com.iprody.crm.inquiry_service.TestUtils.createValidInquiryUpdateDtoRq;
import static com.iprody.crm.inquiry_service.TestUtils.AMOUNT_OF_ELEMENTS_PER_PAGE;
import static org.assertj.core.api.Assertions.assertThat;

@TestInstance(TestInstance.Lifecycle.PER_CLASS)
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
@Testcontainers
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@AutoConfigureWebTestClient
public class InquiryControllerIntegrationTest {

    private InquiryDtoResponse inquiryDto;

    @Container
    private static final PostgreSQLContainer<?> POSTGRESQL_CONTAINER = new PostgreSQLContainer<>("postgres:13-alpine")
            .withDatabaseName("default")
            .withUsername("default")
            .withPassword("default");

    @Container
    private static final GenericContainer<?> WIREMOCK_CONTAINER = new GenericContainer<>("wiremock/wiremock:2.35.0")
            .withExposedPorts(8080)
            .withCommand("--verbose");

    @Container
    private static final KafkaContainer KAFKA_CONTAINER = new KafkaContainer(DockerImageName
            .parse("confluentinc/cp-kafka:5.4.3"));

    static {
        POSTGRESQL_CONTAINER.start();
        WIREMOCK_CONTAINER.start();
        KAFKA_CONTAINER.start();
    }

    @Autowired
    private WebTestClient webTestClient;

    @DynamicPropertySource
    static void jdbcProps(final DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", POSTGRESQL_CONTAINER::getJdbcUrl);
        registry.add("spring.datasource.password", POSTGRESQL_CONTAINER::getPassword);
        registry.add("spring.datasource.username", POSTGRESQL_CONTAINER::getUsername);
        registry.add("spring.datasource.driver-class-name", () -> "org.postgresql.Driver");
        registry.add("spring.datasource.hikari.connection-init-sql", () -> "SET TIME ZONE 'UTC'");

        String wmBase = String.format("http://localhost:%d", WIREMOCK_CONTAINER.getMappedPort(8080));
        registry.add("customer-service.url", () -> wmBase);

        registry.add("spring.kafka.bootstrap-servers", KAFKA_CONTAINER::getBootstrapServers);
    }

    @BeforeAll
    void setUpWiremockStubs() {
        Integer mappedPort = WIREMOCK_CONTAINER.getMappedPort(8080);
        WireMock.configureFor("localhost", mappedPort);
        stubFor(get(urlPathMatching("/get/1"))
                .willReturn(aResponse()
                        .withStatus(200)
                        .withHeader("Content-Type", "application/json")
                        .withBody("""
                                {
                                  "id": 1,
                                  "name": "John",
                                  "surname": "Doe",
                                  "country": {
                                    "id": 1,
                                    "countryCode": "US",
                                    "name": "United States",
                                    "createdAt": "2025-05-25T13:12:30.682164Z",
                                    "updatedAt": "2025-05-25T13:12:30.682164Z"
                                  },
                                  "contactDetails": {
                                    "id": 1,
                                    "email": "john.doe@example.com",
                                    "telegramId": "@johndoe",
                                    "createdAt": "2025-05-25T13:12:30.682164Z",
                                    "updatedAt": "2025-05-25T13:12:30.682164Z"
                                  },
                                  "profileRefId": 1
                                }""")
                )
        );
    }

    @Test
    @Order(1)
    void testCreateInquiry() {
        inquiryDto = webTestClient.post()
                .uri("/api/v1/inquiry")
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(createValidInquiryCreationDtoRq())
                .exchange()
                .expectStatus().isCreated()
                .expectHeader().contentType(MediaType.APPLICATION_JSON)
                .expectBody(InquiryDtoResponse.class)
                .returnResult().getResponseBody();
        assert inquiryDto != null;
        assert inquiryDto.getGuid() != null;
    }

    @Test
    @Order(2)
    void testUpdateInquiry() {
        InquiryDtoResponse inquiryDtoResponse = webTestClient.put()
                .uri("/api/v1/inquiry/{id}", inquiryDto.getGuid())
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(createValidInquiryUpdateDtoRq())
                .exchange()
                .expectStatus().isOk()
                .expectHeader().contentType(MediaType.APPLICATION_JSON)
                .expectBody(InquiryDtoResponse.class)
                .returnResult().getResponseBody();
        assert inquiryDtoResponse != null;
        assert inquiryDtoResponse.getGuid() != null;
    }

    @Test
    @Order(3)
    void testGetInquiry() {
        webTestClient.get()
                .uri("/api/v1/inquiry/{id}", inquiryDto.getGuid())
                .accept(MediaType.APPLICATION_JSON)
                .exchange()
                .expectStatus().isOk()
                .expectHeader().contentType(MediaType.APPLICATION_JSON)
                .expectBody()
                .jsonPath("$.guid").isEqualTo(inquiryDto.getGuid())
                .jsonPath("$.status").isEqualTo(Status.PAID.toString())
                .jsonPath("$.customerRefId").isEqualTo(inquiryDto.getCustomerRefId());
    }

    @Test
    @Order(4)
    void testGetAllInquiry() {
        webTestClient.get()
                .uri(uriBuilder -> uriBuilder.path("/api/v1/inquiry")
                        .queryParam("pages", 0)
                        .queryParam("elementsPerPage", AMOUNT_OF_ELEMENTS_PER_PAGE)
                        .queryParam("sortBy", "createdAt")
                        .queryParam("sortOrder", "desc")
                        .build())
                .accept(MediaType.APPLICATION_JSON)
                .exchange()
                .expectStatus().isOk()
                .expectHeader().contentType(MediaType.APPLICATION_JSON)
                .expectBodyList(InquiryDtoResponse.class)
                .hasSize(1)
                .value(list -> assertThat(list.getFirst().getGuid())
                        .isEqualTo(inquiryDto.getGuid()));
    }

    @Test
    @Order(5)
    void testDeleteInquiry() {
        webTestClient.delete()
                .uri("/api/v1/inquiry/{id}", inquiryDto.getGuid())
                .exchange()
                .expectStatus().isOk();
    }

    @Test
    @Order(6)
    void testInquiryNotFound() {
        webTestClient.get()
                .uri("/api/v1/inquiry/{id}", inquiryDto.getGuid())
                .accept(MediaType.APPLICATION_JSON)
                .exchange()
                .expectStatus().is4xxClientError()
                .expectHeader().contentType(MediaType.APPLICATION_JSON)
                .expectBody()
                .jsonPath("$.errorCode", "NOT_FOUND");
    }
}
