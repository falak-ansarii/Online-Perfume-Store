package com.onlineperfumehub.controller;

import com.onlineperfumehub.repository.PerfumeRepository;
import org.springframework.aot.generate.Generated;
import org.springframework.beans.factory.aot.BeanInstanceSupplier;
import org.springframework.beans.factory.config.BeanDefinition;
import org.springframework.beans.factory.support.RootBeanDefinition;

/**
 * Bean definitions for {@link PerfumeController}.
 */
@Generated
public class PerfumeController__BeanDefinitions {
  /**
   * Get the bean instance supplier for 'perfumeController'.
   */
  private static BeanInstanceSupplier<PerfumeController> getPerfumeControllerInstanceSupplier() {
    return BeanInstanceSupplier.<PerfumeController>forConstructor(PerfumeRepository.class)
            .withGenerator((registeredBean, args) -> new PerfumeController(args.get(0)));
  }

  /**
   * Get the bean definition for 'perfumeController'.
   */
  public static BeanDefinition getPerfumeControllerBeanDefinition() {
    RootBeanDefinition beanDefinition = new RootBeanDefinition(PerfumeController.class);
    beanDefinition.setInstanceSupplier(getPerfumeControllerInstanceSupplier());
    return beanDefinition;
  }
}
