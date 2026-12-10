package com.onlineperfumehub.service;

import com.onlineperfumehub.repository.UserRepository;
import org.springframework.aot.generate.Generated;
import org.springframework.beans.factory.aot.BeanInstanceSupplier;
import org.springframework.beans.factory.config.BeanDefinition;
import org.springframework.beans.factory.support.InstanceSupplier;
import org.springframework.beans.factory.support.RootBeanDefinition;
import org.springframework.mail.javamail.JavaMailSender;

/**
 * Bean definitions for {@link OfferEmailService}.
 */
@Generated
public class OfferEmailService__BeanDefinitions {
  /**
   * Get the bean instance supplier for 'offerEmailService'.
   */
  private static BeanInstanceSupplier<OfferEmailService> getOfferEmailServiceInstanceSupplier() {
    return BeanInstanceSupplier.<OfferEmailService>forConstructor(JavaMailSender.class, UserRepository.class)
            .withGenerator((registeredBean, args) -> new OfferEmailService(args.get(0), args.get(1)));
  }

  /**
   * Get the bean definition for 'offerEmailService'.
   */
  public static BeanDefinition getOfferEmailServiceBeanDefinition() {
    RootBeanDefinition beanDefinition = new RootBeanDefinition(OfferEmailService.class);
    InstanceSupplier<OfferEmailService> instanceSupplier = getOfferEmailServiceInstanceSupplier();
    instanceSupplier = instanceSupplier.andThen(OfferEmailService__Autowiring::apply);
    beanDefinition.setInstanceSupplier(instanceSupplier);
    return beanDefinition;
  }
}
