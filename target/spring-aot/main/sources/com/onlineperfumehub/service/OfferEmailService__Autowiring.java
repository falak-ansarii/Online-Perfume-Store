package com.onlineperfumehub.service;

import org.springframework.aot.generate.Generated;
import org.springframework.beans.factory.aot.AutowiredFieldValueResolver;
import org.springframework.beans.factory.support.RegisteredBean;

/**
 * Autowiring for {@link OfferEmailService}.
 */
@Generated
public class OfferEmailService__Autowiring {
  /**
   * Apply the autowiring.
   */
  public static OfferEmailService apply(RegisteredBean registeredBean, OfferEmailService instance) {
    AutowiredFieldValueResolver.forRequiredField("senderEmail").resolveAndSet(registeredBean, instance);
    AutowiredFieldValueResolver.forRequiredField("appBaseUrl").resolveAndSet(registeredBean, instance);
    return instance;
  }
}
