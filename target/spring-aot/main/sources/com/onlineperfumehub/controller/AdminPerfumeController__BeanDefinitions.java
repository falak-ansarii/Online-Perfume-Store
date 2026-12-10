package com.onlineperfumehub.controller;

import com.onlineperfumehub.repository.PerfumeRepository;
import com.onlineperfumehub.service.PerfumeImageStorageService;
import org.springframework.aot.generate.Generated;
import org.springframework.beans.factory.aot.BeanInstanceSupplier;
import org.springframework.beans.factory.config.BeanDefinition;
import org.springframework.beans.factory.support.RootBeanDefinition;

/**
 * Bean definitions for {@link AdminPerfumeController}.
 */
@Generated
public class AdminPerfumeController__BeanDefinitions {
  /**
   * Get the bean instance supplier for 'adminPerfumeController'.
   */
  private static BeanInstanceSupplier<AdminPerfumeController> getAdminPerfumeControllerInstanceSupplier(
      ) {
    return BeanInstanceSupplier.<AdminPerfumeController>forConstructor(PerfumeRepository.class, PerfumeImageStorageService.class)
            .withGenerator((registeredBean, args) -> new AdminPerfumeController(args.get(0), args.get(1)));
  }

  /**
   * Get the bean definition for 'adminPerfumeController'.
   */
  public static BeanDefinition getAdminPerfumeControllerBeanDefinition() {
    RootBeanDefinition beanDefinition = new RootBeanDefinition(AdminPerfumeController.class);
    beanDefinition.setInstanceSupplier(getAdminPerfumeControllerInstanceSupplier());
    return beanDefinition;
  }
}
