package com.onlineperfumehub.controller;

import org.springframework.aot.generate.Generated;
import org.springframework.beans.factory.config.BeanDefinition;
import org.springframework.beans.factory.support.RootBeanDefinition;

/**
 * Bean definitions for {@link GiftController}.
 */
@Generated
public class GiftController__BeanDefinitions {
  /**
   * Get the bean definition for 'giftController'.
   */
  public static BeanDefinition getGiftControllerBeanDefinition() {
    RootBeanDefinition beanDefinition = new RootBeanDefinition(GiftController.class);
    beanDefinition.setInstanceSupplier(GiftController::new);
    return beanDefinition;
  }
}
