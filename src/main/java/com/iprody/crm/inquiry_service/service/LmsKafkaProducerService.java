package com.iprody.crm.inquiry_service.service;

import com.iprody.crm.inquiry_service.dto.inquiry.InquiryDtoResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j
public class LmsKafkaProducerService {
    private final KafkaTemplate<String, InquiryDtoResponse> kafkaTemplate;

    public void sendToLms(final InquiryDtoResponse inquiryDtoResponse) {
        kafkaTemplate.send("inquiryLms", inquiryDtoResponse.getGuid(), inquiryDtoResponse);
        log.info("Sent inquiry to LMS");
    }
}
