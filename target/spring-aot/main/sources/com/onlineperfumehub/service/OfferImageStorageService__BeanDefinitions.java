package com.onlineperfumehub.service;

import org.springframework.aot.generate.Generated;
import org.springframework.beans.factory.config.BeanDefinition;
import org.springframework.beans.factory.support.RootBeanDefinition;

/**
 * Bean definitions for {@link OfferImageStorageService}.
 */
@Generated
public class OfferImageStorageService__BeanDefinitions {
  /**
   * Get the bean definition for 'offerImageStorageService'.
   */
  public static BeanDefinition getOfferImageStorageServiceBeanDefinition() {
    RootBeanDefinition beanDefinition = new RootBeanDefinition(OfferImageStorageService.class);
    beanDefinition.setInstanceSupplier(OfferImageStorageService::new);
    return beanDefinition;
  }
}
