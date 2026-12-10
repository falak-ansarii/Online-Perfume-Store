package com.onlineperfumehub.repository;

import com.onlineperfumehub.entity.OfferNotification;
import jakarta.persistence.EntityManager;
import jakarta.persistence.Query;
import java.lang.Integer;
import java.lang.Long;
import java.lang.String;
import java.util.List;
import java.util.Optional;
import org.springframework.aot.generate.Generated;
import org.springframework.data.jpa.repository.aot.AotRepositoryFragmentSupport;
import org.springframework.data.jpa.repository.query.QueryEnhancerSelector;
import org.springframework.data.repository.core.support.RepositoryFactoryBeanSupport;

/**
 * AOT generated JPA repository implementation for {@link OfferNotificationRepository}.
 */
@Generated
public class OfferNotificationRepositoryImpl__AotRepository extends AotRepositoryFragmentSupport {
  private final RepositoryFactoryBeanSupport.FragmentCreationContext context;

  private final EntityManager entityManager;

  public OfferNotificationRepositoryImpl__AotRepository(EntityManager entityManager,
      RepositoryFactoryBeanSupport.FragmentCreationContext context) {
    super(QueryEnhancerSelector.DEFAULT_SELECTOR, context);
    this.entityManager = entityManager;
    this.context = context;
  }

  /**
   * AOT generated implementation of {@link OfferNotificationRepository#countByRecipientEmailIgnoreCaseAndReadFalse(java.lang.String)}.
   */
  public long countByRecipientEmailIgnoreCaseAndReadFalse(String recipientEmail) {
    String queryString = "SELECT COUNT(o) FROM OfferNotification o WHERE UPPER(o.recipientEmail) = UPPER(:recipientEmail) AND o.read = FALSE";
    Query query = this.entityManager.createQuery(queryString);
    query.setParameter("recipientEmail", recipientEmail != null ? recipientEmail.toUpperCase() : recipientEmail);

    return (Long) convertOne(query.getSingleResultOrNull(), false, Long.class);
  }

  /**
   * AOT generated implementation of {@link OfferNotificationRepository#findByIdAndRecipientEmailIgnoreCase(java.lang.Long,java.lang.String)}.
   */
  public Optional<OfferNotification> findByIdAndRecipientEmailIgnoreCase(Long id,
      String recipientEmail) {
    String queryString = "SELECT o FROM OfferNotification o WHERE o.id = :id AND UPPER(o.recipientEmail) = UPPER(:recipientEmail)";
    Query query = this.entityManager.createQuery(queryString);
    query.setParameter("id", id);
    query.setParameter("recipientEmail", recipientEmail != null ? recipientEmail.toUpperCase() : recipientEmail);

    return Optional.ofNullable((OfferNotification) convertOne(query.getSingleResultOrNull(), false, OfferNotification.class));
  }

  /**
   * AOT generated implementation of {@link OfferNotificationRepository#findTop20ByRecipientEmailIgnoreCaseOrderByIdDesc(java.lang.String)}.
   */
  public List<OfferNotification> findTop20ByRecipientEmailIgnoreCaseOrderByIdDesc(
      String recipientEmail) {
    String queryString = "SELECT o FROM OfferNotification o WHERE UPPER(o.recipientEmail) = UPPER(:recipientEmail) ORDER BY o.id desc";
    Query query = this.entityManager.createQuery(queryString);
    query.setParameter("recipientEmail", recipientEmail != null ? recipientEmail.toUpperCase() : recipientEmail);
    if (query.getMaxResults() != Integer.MAX_VALUE) {
      if (query.getMaxResults() > 20 && query.getFirstResult() > 0) {
        query.setFirstResult(query.getFirstResult() - (query.getMaxResults() - 20));
      }
    }
    query.setMaxResults(20);

    return (List<OfferNotification>) query.getResultList();
  }
}
