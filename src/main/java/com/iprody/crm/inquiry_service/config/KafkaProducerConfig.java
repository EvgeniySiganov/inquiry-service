package com.iprody.crm.inquiry_service.config;

import com.iprody.crm.inquiry_service.dto.inquiry.InquiryDtoResponse;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.core.ProducerFactory;

@Configuration
public class KafkaProducerConfig {
    @Bean
    public KafkaTemplate<String, InquiryDtoResponse> kafkaTemplate(
            final ProducerFactory<String, InquiryDtoResponse> producerFactory) {
        return new KafkaTemplate<>(producerFactory);
    }
}
