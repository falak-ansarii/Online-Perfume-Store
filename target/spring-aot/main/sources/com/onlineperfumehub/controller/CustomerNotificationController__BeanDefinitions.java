package com.onlineperfumehub.controller;

import com.onlineperfumehub.repository.OfferNotificationRepository;
import com.onlineperfumehub.repository.OfferRepository;
import org.springframework.aot.generate.Generated;
import org.springframework.beans.factory.aot.BeanInstanceSupplier;
import org.springframework.beans.factory.config.BeanDefinition;
import org.springframework.beans.factory.support.RootBeanDefinition;

/**
 * Bean definitions for {@link CustomerNotificationController}.
 */
@Generated
public class CustomerNotificationController__BeanDefinitions {
  /**
   * Get the bean instance supplier for 'customerNotificationController'.
   */
  private static BeanInstanceSupplier<CustomerNotificationController> getCustomerNotificationControllerInstanceSupplier(
      ) {
    return BeanInstanceSupplier.<CustomerNotificationController>forConstructor(OfferNotificationRepository.class, OfferRepository.class)
            .withGenerator((registeredBean, args) -> new CustomerNotificationController(args.get(0), args.get(1)));
  }

  /**
   * Get the bean definition for 'customerNotificationController'.
   */
  public static BeanDefinition getCustomerNotificationControllerBeanDefinition() {
    RootBeanDefinition beanDefinition = new RootBeanDefinition(CustomerNotificationController.class);
    beanDefinition.setInstanceSupplier(getCustomerNotificationControllerInstanceSupplier());
    return beanDefinition;
  }
}
