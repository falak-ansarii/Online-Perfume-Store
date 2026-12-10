package com.onlineperfumehub.service;

import com.onlineperfumehub.repository.OfferNotificationRepository;
import com.onlineperfumehub.repository.UserRepository;
import org.springframework.aot.generate.Generated;
import org.springframework.beans.factory.aot.BeanInstanceSupplier;
import org.springframework.beans.factory.config.BeanDefinition;
import org.springframework.beans.factory.support.RootBeanDefinition;

/**
 * Bean definitions for {@link OfferNotificationService}.
 */
@Generated
public class OfferNotificationService__BeanDefinitions {
  /**
   * Get the bean instance supplier for 'offerNotificationService'.
   */
  private static BeanInstanceSupplier<OfferNotificationService> getOfferNotificationServiceInstanceSupplier(
      ) {
    return BeanInstanceSupplier.<OfferNotificationService>forConstructor(OfferNotificationRepository.class, UserRepository.class)
            .withGenerator((registeredBean, args) -> new OfferNotificationService(args.get(0), args.get(1)));
  }

  /**
   * Get the bean definition for 'offerNotificationService'.
   */
  public static BeanDefinition getOfferNotificationServiceBeanDefinition() {
    RootBeanDefinition beanDefinition = new RootBeanDefinition(OfferNotificationService.class);
    beanDefinition.setInstanceSupplier(getOfferNotificationServiceInstanceSupplier());
    return beanDefinition;
  }
}
