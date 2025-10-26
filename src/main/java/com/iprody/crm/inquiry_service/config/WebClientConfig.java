package com.iprody.crm.inquiry_service.config;

import io.netty.handler.logging.LogLevel;
import io.netty.handler.ssl.SslContext;
import io.netty.handler.ssl.SslContextBuilder;
import io.netty.handler.ssl.SslHandler;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.Resource;
import org.springframework.http.client.reactive.ReactorClientHttpConnector;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.beans.factory.annotation.Value;
import reactor.netty.http.client.HttpClient;
import reactor.netty.transport.logging.AdvancedByteBufFormat;

import javax.net.ssl.SSLSession;
import javax.net.ssl.TrustManagerFactory;
import java.io.InputStream;
import java.security.KeyStore;
import java.security.cert.Certificate;
import java.security.cert.X509Certificate;

@Configuration
@Slf4j
public class WebClientConfig {

    @Value("classpath:security/truststore.jks")
    private Resource trustStoreResource;

    @Value("${server.ssl.trust-store-password}")
    private String trustStorePassword;

    @Value("${customer-service.url}")
    private String baseUrl;

    @Bean
    WebClient customWebClient() throws Exception {
        KeyStore keyStore = KeyStore.getInstance("JKS");

        try (InputStream inputStream = trustStoreResource.getInputStream()) {
            keyStore.load(inputStream, trustStorePassword.toCharArray());
        }

        TrustManagerFactory trustManagerFactory = TrustManagerFactory
                .getInstance(TrustManagerFactory.getDefaultAlgorithm());

        trustManagerFactory.init(keyStore);

        SslContext sslContext = SslContextBuilder.forClient()
                .trustManager(trustManagerFactory)
                .build();

        HttpClient httpClient = HttpClient.create()
                .wiretap("reactor.netty.http.client.HttpClient",
                        LogLevel.DEBUG, AdvancedByteBufFormat.TEXTUAL)
                .doOnConnected(connection -> {
                    SslHandler sslHandler = connection.channel().pipeline().get(SslHandler.class);
                    if (sslHandler != null) {
                        sslHandler.handshakeFuture().addListener(future -> {
                            if (!future.isSuccess()) {
                                log.error("Error while handling SSL handshake", future.cause());
                            }
                            SSLSession sslSession = sslHandler.engine().getSession();
                            log.info("SSL session: {}", sslSession);
                            log.info("SSL session ID: {}", sslSession.getId());
                            log.info("SSL protocol: {}", sslSession.getProtocol());
                            log.info("SSL chipher: {}", sslSession.getCipherSuite());
                            Certificate[] certs = sslSession.getPeerCertificates();
                            if (certs.length > 0 && certs[0] instanceof X509Certificate cert) {
                                log.info("→   peer CN = {}", cert.getSubjectX500Principal());
                                log.info("→   SANs    = {}", cert.getSubjectAlternativeNames());
                            }
                        });
                    }
                })
                .secure(sslContextSpec -> sslContextSpec.sslContext(sslContext));

        return WebClient.builder()
                .baseUrl(baseUrl)
                .clientConnector(new ReactorClientHttpConnector(httpClient))
                .build();
    }
}
