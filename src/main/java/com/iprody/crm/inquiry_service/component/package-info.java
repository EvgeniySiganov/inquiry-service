/**
 * This package contains the classes for the components of application.
 *
 * <p>
 * These classes realise components.
 * # on dev (HTTP)
 * curl http://localhost:8080/actuator/health
 * curl http://localhost:8080/actuator/info
 * curl http://localhost:8080/actuator/certificate-info

 * # on prod (HTTPS – skip cert validation with -k)
 * curl -k https://localhost:8443/actuator/health
 * curl -k https://localhost:8443/actuator/liquibase
 * curl -k https://localhost:8443/actuator/certificate-info
 * </p>
 *
 * <p>
 * The package includes:
 * </p>
 *
 * <ul>
 *   <li>
 *     {@link com.iprody.crm.inquiry_service.component.CertificateInfoEndpoint} —
 *      class for getting the information about the certificate by /actuator/certificate-info
 *   </li>
 *
 *   <li>
 *     {@link com.iprody.crm.inquiry_service.component.CustomHealthIndicator} —
 *      class for display of application status
 *   </li>
 * </ul>
 */
package com.iprody.crm.inquiry_service.component;
