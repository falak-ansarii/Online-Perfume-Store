package com.onlineperfumehub.controller;

import com.onlineperfumehub.repository.OfferNotificationRepository;
import com.onlineperfumehub.repository.OfferRepository;
import com.onlineperfumehub.repository.UserRepository;
import com.onlineperfumehub.service.OfferEmailService;
import com.onlineperfumehub.service.OfferImageStorageService;
import org.springframework.aot.generate.Generated;
import org.springframework.beans.factory.aot.BeanInstanceSupplier;
import org.springframework.beans.factory.config.BeanDefinition;
import org.springframework.beans.factory.support.RootBeanDefinition;

/**
 * Bean definitions for {@link AdminOfferController}.
 */
@Generated
public class AdminOfferController__BeanDefinitions {
  /**
   * Get the bean instance supplier for 'adminOfferController'.
   */
  private static BeanInstanceSupplier<AdminOfferController> getAdminOfferControllerInstanceSupplier(
      ) {
    return BeanInstanceSupplier.<AdminOfferController>forConstructor(OfferRepository.class, UserRepository.class, OfferNotificationRepository.class, OfferImageStorageService.class, OfferEmailService.class)
            .withGenerator((registeredBean, args) -> new AdminOfferController(args.get(0), args.get(1), args.get(2), args.get(3), args.get(4)));
  }

  /**
   * Get the bean definition for 'adminOfferController'.
   */
  public static BeanDefinition getAdminOfferControllerBeanDefinition() {
    RootBeanDefinition beanDefinition = new RootBeanDefinition(AdminOfferController.class);
    beanDefinition.setInstanceSupplier(getAdminOfferControllerInstanceSupplier());
    return beanDefinition;
  }
}
