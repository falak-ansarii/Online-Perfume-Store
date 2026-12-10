package com.onlineperfumehub.repository;

import com.onlineperfumehub.entity.Order;
import jakarta.persistence.EntityManager;
import jakarta.persistence.Query;
import java.lang.Long;
import java.lang.String;
import java.util.List;
import java.util.Optional;
import org.springframework.aot.generate.Generated;
import org.springframework.data.jpa.repository.aot.AotRepositoryFragmentSupport;
import org.springframework.data.jpa.repository.query.QueryEnhancerSelector;
import org.springframework.data.repository.core.support.RepositoryFactoryBeanSupport;
import org.springframework.data.repository.query.Param;

/**
 * AOT generated JPA repository implementation for {@link OrderRepository}.
 */
@Generated
public class OrderRepositoryImpl__AotRepository extends AotRepositoryFragmentSupport {
  private final RepositoryFactoryBeanSupport.FragmentCreationContext context;

  private final EntityManager entityManager;

  public OrderRepositoryImpl__AotRepository(EntityManager entityManager,
      RepositoryFactoryBeanSupport.FragmentCreationContext context) {
    super(QueryEnhancerSelector.DEFAULT_SELECTOR, context);
    this.entityManager = entityManager;
    this.context = context;
  }

  /**
   * AOT generated implementation of {@link OrderRepository#findAllByOrderByOrderDateDesc()}.
   */
  public List<Order> findAllByOrderByOrderDateDesc() {
    String queryString = "SELECT o FROM Order o ORDER BY o.orderDate desc";
    Query query = this.entityManager.createQuery(queryString);

    return (List<Order>) query.getResultList();
  }

  /**
   * AOT generated implementation of {@link OrderRepository#findByEmailOrderByOrderDateDesc(java.lang.String)}.
   */
  public List<Order> findByEmailOrderByOrderDateDesc(String email) {
    String queryString = "SELECT o FROM Order o WHERE o.email = :email ORDER BY o.orderDate desc";
    Query query = this.entityManager.createQuery(queryString);
    query.setParameter("email", email);

    return (List<Order>) query.getResultList();
  }

  /**
   * AOT generated implementation of {@link OrderRepository#findByOrderStatusIgnoreCase(java.lang.String)}.
   */
  public List<Order> findByOrderStatusIgnoreCase(String orderStatus) {
    String queryString = "SELECT o FROM Order o WHERE UPPER(o.orderStatus) = UPPER(:orderStatus)";
    Query query = this.entityManager.createQuery(queryString);
    query.setParameter("orderStatus", orderStatus != null ? orderStatus.toUpperCase() : orderStatus);

    return (List<Order>) query.getResultList();
  }

  /**
   * AOT generated implementation of {@link OrderRepository#findByPaymentStatusIgnoreCase(java.lang.String)}.
   */
  public List<Order> findByPaymentStatusIgnoreCase(String paymentStatus) {
    String queryString = "SELECT o FROM Order o WHERE UPPER(o.paymentStatus) = UPPER(:paymentStatus)";
    Query query = this.entityManager.createQuery(queryString);
    query.setParameter("paymentStatus", paymentStatus != null ? paymentStatus.toUpperCase() : paymentStatus);

    return (List<Order>) query.getResultList();
  }

  /**
   * AOT generated implementation of {@link OrderRepository#findOrderWithItemsById(java.lang.Long)}.
   */
  public Optional<Order> findOrderWithItemsById(@Param("id") Long id) {
    String queryString = "SELECT DISTINCT o FROM Order o LEFT JOIN FETCH o.items WHERE o.id = :id";
    Query query = this.entityManager.createQuery(queryString);
    query.setParameter("id", id);

    return Optional.ofNullable((Order) convertOne(query.getSingleResultOrNull(), false, Order.class));
  }
}
