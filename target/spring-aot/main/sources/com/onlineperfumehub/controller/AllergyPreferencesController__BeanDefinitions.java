package com.onlineperfumehub.controller;

import org.springframework.aot.generate.Generated;
import org.springframework.beans.factory.config.BeanDefinition;
import org.springframework.beans.factory.support.RootBeanDefinition;

/**
 * Bean definitions for {@link AllergyPreferencesController}.
 */
@Generated
public class AllergyPreferencesController__BeanDefinitions {
  /**
   * Get the bean definition for 'allergyPreferencesController'.
   */
  public static BeanDefinition getAllergyPreferencesControllerBeanDefinition() {
    RootBeanDefinition beanDefinition = new RootBeanDefinition(AllergyPreferencesController.class);
    beanDefinition.setInstanceSupplier(AllergyPreferencesController::new);
    return beanDefinition;
  }
}
