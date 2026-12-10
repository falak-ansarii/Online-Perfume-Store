package com.onlineperfumehub.repository;

import com.onlineperfumehub.entity.PaymentTransaction;
import jakarta.persistence.EntityManager;
import jakarta.persistence.Query;
import java.lang.Integer;
import java.lang.Long;
import java.lang.String;
import java.util.Optional;
import org.springframework.aot.generate.Generated;
import org.springframework.data.jpa.repository.aot.AotRepositoryFragmentSupport;
import org.springframework.data.jpa.repository.query.QueryEnhancerSelector;
import org.springframework.data.repository.core.support.RepositoryFactoryBeanSupport;

/**
 * AOT generated JPA repository implementation for {@link PaymentTransactionRepository}.
 */
@Generated
public class PaymentTransactionRepositoryImpl__AotRepository extends AotRepositoryFragmentSupport {
  private final RepositoryFactoryBeanSupport.FragmentCreationContext context;

  private final EntityManager entityManager;

  public PaymentTransactionRepositoryImpl__AotRepository(EntityManager entityManager,
      RepositoryFactoryBeanSupport.FragmentCreationContext context) {
    super(QueryEnhancerSelector.DEFAULT_SELECTOR, context);
    this.entityManager = entityManager;
    this.context = context;
  }

  /**
   * AOT generated implementation of {@link PaymentTransactionRepository#findFirstByOrderIdOrderByIdDesc(java.lang.Long)}.
   */
  public Optional<PaymentTransaction> findFirstByOrderIdOrderByIdDesc(Long orderId) {
    String queryString = "SELECT p FROM PaymentTransaction p WHERE p.orderId = :orderId ORDER BY p.id desc";
    Query query = this.entityManager.createQuery(queryString);
    query.setParameter("orderId", orderId);
    if (query.getMaxResults() != Integer.MAX_VALUE) {
      if (query.getMaxResults() > 1 && query.getFirstResult() > 0) {
        query.setFirstResult(query.getFirstResult() - (query.getMaxResults() - 1));
      }
    }
    query.setMaxResults(1);

    return Optional.ofNullable((PaymentTransaction) convertOne(query.getSingleResultOrNull(), false, PaymentTransaction.class));
  }
}
