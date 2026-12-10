package com.onlineperfumehub.controller;

import com.onlineperfumehub.repository.PerfumeIngredientInfoRepository;
import org.springframework.aot.generate.Generated;
import org.springframework.beans.factory.aot.BeanInstanceSupplier;
import org.springframework.beans.factory.config.BeanDefinition;
import org.springframework.beans.factory.support.RootBeanDefinition;

/**
 * Bean definitions for {@link PerfumeIngredientInfoController}.
 */
@Generated
public class PerfumeIngredientInfoController__BeanDefinitions {
  /**
   * Get the bean instance supplier for 'perfumeIngredientInfoController'.
   */
  private static BeanInstanceSupplier<PerfumeIngredientInfoController> getPerfumeIngredientInfoControllerInstanceSupplier(
      ) {
    return BeanInstanceSupplier.<PerfumeIngredientInfoController>forConstructor(PerfumeIngredientInfoRepository.class)
            .withGenerator((registeredBean, args) -> new PerfumeIngredientInfoController(args.get(0)));
  }

  /**
   * Get the bean definition for 'perfumeIngredientInfoController'.
   */
  public static BeanDefinition getPerfumeIngredientInfoControllerBeanDefinition() {
    RootBeanDefinition beanDefinition = new RootBeanDefinition(PerfumeIngredientInfoController.class);
    beanDefinition.setInstanceSupplier(getPerfumeIngredientInfoControllerInstanceSupplier());
    return beanDefinition;
  }
}
