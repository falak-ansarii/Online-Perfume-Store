package com.onlineperfumehub;

import org.springframework.aot.generate.Generated;
import org.springframework.beans.factory.config.BeanDefinition;
import org.springframework.beans.factory.support.RootBeanDefinition;

/**
 * Bean definitions for {@link OnlinePerfumeHubApplication}.
 */
@Generated
public class OnlinePerfumeHubApplication__BeanDefinitions {
  /**
   * Get the bean definition for 'onlinePerfumeHubApplication'.
   */
  public static BeanDefinition getOnlinePerfumeHubApplicationBeanDefinition() {
    RootBeanDefinition beanDefinition = new RootBeanDefinition(OnlinePerfumeHubApplication.class);
    beanDefinition.setInstanceSupplier(OnlinePerfumeHubApplication::new);
    return beanDefinition;
  }
}
