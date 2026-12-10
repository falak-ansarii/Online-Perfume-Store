package com.onlineperfumehub.controller;

import com.onlineperfumehub.repository.GiftProductRepository;
import com.onlineperfumehub.service.GiftImageStorageService;
import org.springframework.aot.generate.Generated;
import org.springframework.beans.factory.aot.BeanInstanceSupplier;
import org.springframework.beans.factory.config.BeanDefinition;
import org.springframework.beans.factory.support.RootBeanDefinition;

/**
 * Bean definitions for {@link AdminGiftController}.
 */
@Generated
public class AdminGiftController__BeanDefinitions {
  /**
   * Get the bean instance supplier for 'adminGiftController'.
   */
  private static BeanInstanceSupplier<AdminGiftController> getAdminGiftControllerInstanceSupplier(
      ) {
    return BeanInstanceSupplier.<AdminGiftController>forConstructor(GiftProductRepository.class, GiftImageStorageService.class)
            .withGenerator((registeredBean, args) -> new AdminGiftController(args.get(0), args.get(1)));
  }

  /**
   * Get the bean definition for 'adminGiftController'.
   */
  public static BeanDefinition getAdminGiftControllerBeanDefinition() {
    RootBeanDefinition beanDefinition = new RootBeanDefinition(AdminGiftController.class);
    beanDefinition.setInstanceSupplier(getAdminGiftControllerInstanceSupplier());
    return beanDefinition;
  }
}
