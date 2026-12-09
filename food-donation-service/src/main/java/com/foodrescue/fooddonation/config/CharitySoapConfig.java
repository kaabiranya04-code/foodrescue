
package com.foodrescue.fooddonation.config;

import java.time.Duration;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.webservices.client.WebServiceTemplateBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.oxm.jaxb.Jaxb2Marshaller;
import org.springframework.ws.client.core.WebServiceTemplate;
import org.springframework.ws.transport.http.HttpUrlConnectionMessageSender;

@Configuration
public class CharitySoapConfig {

    @Bean
    public Jaxb2Marshaller charityMarshaller() {
        Jaxb2Marshaller marshaller = new Jaxb2Marshaller();
        marshaller.setContextPath("com.foodrescue.fooddonation.soap.generated");
        return marshaller;
    }

    @Bean
    public WebServiceTemplate charityWebServiceTemplate(
            WebServiceTemplateBuilder builder,
            Jaxb2Marshaller charityMarshaller,
            @Value("${charity.soap.url:http://localhost:8083/ws}") String url,
            @Value("${charity.soap.connect-timeout-ms:2000}") long connectTimeoutMs,
            @Value("${charity.soap.read-timeout-ms:3000}") long readTimeoutMs) {

        HttpUrlConnectionMessageSender messageSender =
                new HttpUrlConnectionMessageSender();

        messageSender.setConnectionTimeout(Duration.ofMillis(connectTimeoutMs));
        messageSender.setReadTimeout(Duration.ofMillis(readTimeoutMs));

        WebServiceTemplate template = builder
                .setMarshaller(charityMarshaller)
                .setUnmarshaller(charityMarshaller)
                .setDefaultUri(url)
                .build();

        template.setMessageSender(messageSender);

        return template;
    }
}
