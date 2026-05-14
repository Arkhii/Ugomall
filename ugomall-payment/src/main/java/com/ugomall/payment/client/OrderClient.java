package com.ugomall.payment.client;

import com.ugomall.common.result.Result;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

@Component
@RequiredArgsConstructor
public class OrderClient {

    private final RestTemplate restTemplate;

    @SuppressWarnings("unchecked")
    public void markPaid(Long orderId) {
        String url = "http://ugomall-order/internal/orders/" + orderId + "/paid";
        Result<Void> result = restTemplate.postForObject(url, null, Result.class);
        if (result == null || !result.isSuccess()) {
            String message = result == null ? "empty response" : result.getMessage();
            throw new IllegalStateException("mark order paid failed: " + message);
        }
    }
}
