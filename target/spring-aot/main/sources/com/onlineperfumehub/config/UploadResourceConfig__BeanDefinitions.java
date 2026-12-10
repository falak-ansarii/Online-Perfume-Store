package com.onlineperfumehub.config;

import org.springframework.aot.generate.Generated;
import org.springframework.beans.factory.config.BeanDefinition;
import org.springframework.beans.factory.support.RootBeanDefinition;
import org.springframework.context.annotation.ConfigurationClassUtils;

/**
 * Bean definitions for {@link UploadResourceConfig}.
 */
@Generated
public class UploadResourceConfig__BeanDefinitions {
  /**
   * Get the bean definition for 'uploadResourceConfig'.
   */
  public static BeanDefinition getUploadResourceConfigBeanDefinition() {
    RootBeanDefinition beanDefinition = new RootBeanDefinition(UploadResourceConfig.class);
    beanDefinition.setTargetType(UploadResourceConfig.class);
    ConfigurationClassUtils.initializeConfigurationClass(UploadResourceConfig.class);
    beanDefinition.setInstanceSupplier(UploadResourceConfig$$SpringCGLIB$$0::new);
    return beanDefinition;
  }
}
