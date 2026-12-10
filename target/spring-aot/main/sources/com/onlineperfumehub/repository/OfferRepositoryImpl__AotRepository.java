package com.onlineperfumehub.repository;

import com.onlineperfumehub.entity.Offer;
import jakarta.persistence.EntityManager;
import jakarta.persistence.Query;
import java.lang.String;
import java.util.List;
import org.springframework.aot.generate.Generated;
import org.springframework.data.jpa.repository.aot.AotRepositoryFragmentSupport;
import org.springframework.data.jpa.repository.query.QueryEnhancerSelector;
import org.springframework.data.repository.core.support.RepositoryFactoryBeanSupport;

/**
 * AOT generated JPA repository implementation for {@link OfferRepository}.
 */
@Generated
public class OfferRepositoryImpl__AotRepository extends AotRepositoryFragmentSupport {
  private final RepositoryFactoryBeanSupport.FragmentCreationContext context;

  private final EntityManager entityManager;

  public OfferRepositoryImpl__AotRepository(EntityManager entityManager,
      RepositoryFactoryBeanSupport.FragmentCreationContext context) {
    super(QueryEnhancerSelector.DEFAULT_SELECTOR, context);
    this.entityManager = entityManager;
    this.context = context;
  }

  /**
   * AOT generated implementation of {@link OfferRepository#findByActiveTrueOrderByIdDesc()}.
   */
  public List<Offer> findByActiveTrueOrderByIdDesc() {
    String queryString = "SELECT o FROM Offer o WHERE o.active = TRUE ORDER BY o.id desc";
    Query query = this.entityManager.createQuery(queryString);

    return (List<Offer>) query.getResultList();
  }
}
