package com.onlineperfumehub.controller;

import com.onlineperfumehub.repository.GiftProductRepository;
import org.springframework.aot.generate.Generated;
import org.springframework.beans.factory.aot.BeanInstanceSupplier;
import org.springframework.beans.factory.config.BeanDefinition;
import org.springframework.beans.factory.support.RootBeanDefinition;

/**
 * Bean definitions for {@link CustomerGiftApiController}.
 */
@Generated
public class CustomerGiftApiController__BeanDefinitions {
  /**
   * Get the bean instance supplier for 'customerGiftApiController'.
   */
  private static BeanInstanceSupplier<CustomerGiftApiController> getCustomerGiftApiControllerInstanceSupplier(
      ) {
    return BeanInstanceSupplier.<CustomerGiftApiController>forConstructor(GiftProductRepository.class)
            .withGenerator((registeredBean, args) -> new CustomerGiftApiController(args.get(0)));
  }

  /**
   * Get the bean definition for 'customerGiftApiController'.
   */
  public static BeanDefinition getCustomerGiftApiControllerBeanDefinition() {
    RootBeanDefinition beanDefinition = new RootBeanDefinition(CustomerGiftApiController.class);
    beanDefinition.setInstanceSupplier(getCustomerGiftApiControllerInstanceSupplier());
    return beanDefinition;
  }
}
