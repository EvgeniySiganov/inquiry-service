/**
 * This package contains custom exception classes and centralized exception handling for the Inquiry Service.
 *
 * <p>Includes:
 * <ul>
 *     <li>{@link com.iprody.crm.inquiry_service.exceptions.InquiryNotFoundException}
 *     - Thrown when an inquiry is not found.
 *     </li>
 *     <li>{@link com.iprody.crm.inquiry_service.exceptions.InquiryValidationException}
 *     - Thrown when inquiry validation fails.
 *     </li>
 *     <li>{@link com.iprody.crm.inquiry_service.exceptions.InquiryUnknownServerError}
 *     - Thrown for unexpected internal server errors.
 *     </li>
 *     <li>{@link com.iprody.crm.inquiry_service.exceptions.ThirdPartyServiceUnavailableException}
 *     - Thrown when an external service is unavailable.
 *     </li>
 *     <li>{@link com.iprody.crm.inquiry_service.exceptions.ExceptionControllerAdvice}
 *     - Global exception handler using Spring's {@code @ControllerAdvice}.
 *     </li>
 *     <li>{@link com.iprody.crm.inquiry_service.exceptions.ErrorCodes}
 *     - Enum representing different types of error codes mapped to HTTP statuses.
 *     </li>
 * </ul>
 */
package com.iprody.crm.inquiry_service.exceptions;
