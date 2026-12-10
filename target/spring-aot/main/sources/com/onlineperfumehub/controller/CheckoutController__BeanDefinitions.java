package com.onlineperfumehub.controller;

import com.onlineperfumehub.repository.OrderRepository;
import org.springframework.aot.generate.Generated;
import org.springframework.beans.factory.aot.BeanInstanceSupplier;
import org.springframework.beans.factory.config.BeanDefinition;
import org.springframework.beans.factory.support.RootBeanDefinition;

/**
 * Bean definitions for {@link CheckoutController}.
 */
@Generated
public class CheckoutController__BeanDefinitions {
  /**
   * Get the bean instance supplier for 'checkoutController'.
   */
  private static BeanInstanceSupplier<CheckoutController> getCheckoutControllerInstanceSupplier() {
    return BeanInstanceSupplier.<CheckoutController>forConstructor(OrderRepository.class)
            .withGenerator((registeredBean, args) -> new CheckoutController(args.get(0)));
  }

  /**
   * Get the bean definition for 'checkoutController'.
   */
  public static BeanDefinition getCheckoutControllerBeanDefinition() {
    RootBeanDefinition beanDefinition = new RootBeanDefinition(CheckoutController.class);
    beanDefinition.setInstanceSupplier(getCheckoutControllerInstanceSupplier());
    return beanDefinition;
  }
}
