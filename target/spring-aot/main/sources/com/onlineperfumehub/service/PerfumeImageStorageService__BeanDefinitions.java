package com.onlineperfumehub.service;

import org.springframework.aot.generate.Generated;
import org.springframework.beans.factory.config.BeanDefinition;
import org.springframework.beans.factory.support.RootBeanDefinition;

/**
 * Bean definitions for {@link PerfumeImageStorageService}.
 */
@Generated
public class PerfumeImageStorageService__BeanDefinitions {
  /**
   * Get the bean definition for 'perfumeImageStorageService'.
   */
  public static BeanDefinition getPerfumeImageStorageServiceBeanDefinition() {
    RootBeanDefinition beanDefinition = new RootBeanDefinition(PerfumeImageStorageService.class);
    beanDefinition.setInstanceSupplier(PerfumeImageStorageService::new);
    return beanDefinition;
  }
}
