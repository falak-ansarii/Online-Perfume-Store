package com.onlineperfumehub.controller;

import com.onlineperfumehub.repository.OfferRepository;
import org.springframework.aot.generate.Generated;
import org.springframework.beans.factory.aot.BeanInstanceSupplier;
import org.springframework.beans.factory.config.BeanDefinition;
import org.springframework.beans.factory.support.RootBeanDefinition;

/**
 * Bean definitions for {@link CustomerOfferApiController}.
 */
@Generated
public class CustomerOfferApiController__BeanDefinitions {
  /**
   * Get the bean instance supplier for 'customerOfferApiController'.
   */
  private static BeanInstanceSupplier<CustomerOfferApiController> getCustomerOfferApiControllerInstanceSupplier(
      ) {
    return BeanInstanceSupplier.<CustomerOfferApiController>forConstructor(OfferRepository.class)
            .withGenerator((registeredBean, args) -> new CustomerOfferApiController(args.get(0)));
  }

  /**
   * Get the bean definition for 'customerOfferApiController'.
   */
  public static BeanDefinition getCustomerOfferApiControllerBeanDefinition() {
    RootBeanDefinition beanDefinition = new RootBeanDefinition(CustomerOfferApiController.class);
    beanDefinition.setInstanceSupplier(getCustomerOfferApiControllerInstanceSupplier());
    return beanDefinition;
  }
}
