package com.claimora.app.kafka;

import com.claimora.app.dto.ClaimSubmittedEvent;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@Slf4j
public class ClaimEventProducer {
    private static final String TOPIC = "claim-submitted";

    private final KafkaTemplate<String, ClaimSubmittedEvent> kafkaTemplate;

    public void publishClaimSubmitted(ClaimSubmittedEvent event) {
        kafkaTemplate.send(
                TOPIC,
                event.getClaimId().toString(),
                event
        );

        log.info("published ClaimSubmittedEvent for claim: {}", event.getClaimId());
    }
}
