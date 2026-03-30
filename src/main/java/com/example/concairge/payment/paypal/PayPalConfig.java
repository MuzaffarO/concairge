package com.example.concairge.payment.paypal;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;

@Configuration
public class PayPalConfig {

    @Value("${paypal.client.id:PAYPAL_CLIENT_ID}")
    private String clientId;

    @Value("${paypal.client.secret:PAYPAL_CLIENT_SECRET}")
    private String clientSecret;

    @Value("${paypal.mode:sandbox}")
    private String mode;

    // TODO: Configure APIContext bean when PayPal SDK is properly set up
    // @Bean
    // public APIContext apiContext() {
    //     return new APIContext(clientId, clientSecret, mode);
    // }
}
