package com.onlineperfumehub.service;

import org.springframework.aot.generate.Generated;
import org.springframework.beans.factory.aot.AutowiredFieldValueResolver;
import org.springframework.beans.factory.support.RegisteredBean;

/**
 * Autowiring for {@link EmailService}.
 */
@Generated
public class EmailService__Autowiring {
  /**
   * Apply the autowiring.
   */
  public static EmailService apply(RegisteredBean registeredBean, EmailService instance) {
    AutowiredFieldValueResolver.forRequiredField("senderEmail").resolveAndSet(registeredBean, instance);
    AutowiredFieldValueResolver.forRequiredField("baseUrl").resolveAndSet(registeredBean, instance);
    return instance;
  }
}
