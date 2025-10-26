package com.iprody.crm.inquiry_service.component;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.actuate.endpoint.annotation.Endpoint;
import org.springframework.boot.actuate.endpoint.annotation.ReadOperation;
import org.springframework.stereotype.Component;

import java.io.FileInputStream;
import java.security.KeyStore;
import java.security.cert.X509Certificate;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Class that provide the information about certificate by actuator.
 */
@Component
@Endpoint(id = "certificate-info")
public class CertificateInfoEndpoint {

    /**
     * Key store password from the properties.
     */
    @Value("${server.ssl.key-store-password}")
    private String password;

    /**
     * Key alias from the properties.
     */
    @Value("${server.ssl.key-alias}")
    private String alias;

    /**
     * The method read certificate from disc and pass the information to the map.
     *
     * @return Map with certificate information
     * @throws Exception
     */
    @ReadOperation
    public Map<String, Object> certificateInfo() throws Exception {
        KeyStore pkcs12 = KeyStore.getInstance("PKCS12");
        char[] passwordCharArray = password.toCharArray();
        try (FileInputStream fileInputStream = new FileInputStream("src/main/resources/keystore.p12")) {
            pkcs12.load(fileInputStream, passwordCharArray);
        }
        X509Certificate certificate = (X509Certificate) pkcs12.getCertificate(alias);
        Map<String, Object> info = new LinkedHashMap<>();
        info.put("Subject", certificate.getSubjectX500Principal().getName());
        info.put("Issuer", certificate.getIssuerX500Principal().getName());
        info.put("SerialNumber", certificate.getSerialNumber().toString());
        info.put("NotBefore", certificate.getNotBefore().toString());
        info.put("NotAfter", certificate.getNotAfter().toString());
        info.put("Signature", certificate.getSignature());
        info.put("KeyUsage", certificate.getKeyUsage());
        info.put("SigAlgName", certificate.getSigAlgName());
        info.put("SigAlgParams", certificate.getSigAlgParams());
        info.put("Version", certificate.getVersion());
        return info;
    }
}
