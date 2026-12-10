package com.onlineperfumehub.service;

import org.springframework.aot.generate.Generated;
import org.springframework.beans.factory.config.BeanDefinition;
import org.springframework.beans.factory.support.RootBeanDefinition;

/**
 * Bean definitions for {@link GiftImageStorageService}.
 */
@Generated
public class GiftImageStorageService__BeanDefinitions {
  /**
   * Get the bean definition for 'giftImageStorageService'.
   */
  public static BeanDefinition getGiftImageStorageServiceBeanDefinition() {
    RootBeanDefinition beanDefinition = new RootBeanDefinition(GiftImageStorageService.class);
    beanDefinition.setInstanceSupplier(GiftImageStorageService::new);
    return beanDefinition;
  }
}
