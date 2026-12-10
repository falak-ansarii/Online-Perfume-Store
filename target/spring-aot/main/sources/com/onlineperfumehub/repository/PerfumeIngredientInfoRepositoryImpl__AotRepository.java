package com.onlineperfumehub.repository;

import com.onlineperfumehub.entity.PerfumeIngredientInfo;
import jakarta.persistence.EntityManager;
import jakarta.persistence.Query;
import java.lang.String;
import java.util.List;
import java.util.Optional;
import org.springframework.aot.generate.Generated;
import org.springframework.data.jpa.repository.aot.AotRepositoryFragmentSupport;
import org.springframework.data.jpa.repository.query.QueryEnhancerSelector;
import org.springframework.data.repository.core.support.RepositoryFactoryBeanSupport;

/**
 * AOT generated JPA repository implementation for {@link PerfumeIngredientInfoRepository}.
 */
@Generated
public class PerfumeIngredientInfoRepositoryImpl__AotRepository extends AotRepositoryFragmentSupport {
  private final RepositoryFactoryBeanSupport.FragmentCreationContext context;

  private final EntityManager entityManager;

  public PerfumeIngredientInfoRepositoryImpl__AotRepository(EntityManager entityManager,
      RepositoryFactoryBeanSupport.FragmentCreationContext context) {
    super(QueryEnhancerSelector.DEFAULT_SELECTOR, context);
    this.entityManager = entityManager;
    this.context = context;
  }

  /**
   * AOT generated implementation of {@link PerfumeIngredientInfoRepository#findByPerfumeNameContainingIgnoreCase(java.lang.String)}.
   */
  public List<PerfumeIngredientInfo> findByPerfumeNameContainingIgnoreCase(String perfumeName) {
    String queryString = "SELECT p FROM PerfumeIngredientInfo p WHERE UPPER(p.perfumeName) LIKE UPPER(:perfumeName) ESCAPE '\\'";
    Query query = this.entityManager.createQuery(queryString);
    query.setParameter("perfumeName", "%%%s%%".formatted(perfumeName != null ? perfumeName.toUpperCase() : perfumeName));

    return (List<PerfumeIngredientInfo>) query.getResultList();
  }

  /**
   * AOT generated implementation of {@link PerfumeIngredientInfoRepository#findByPerfumeNameIgnoreCase(java.lang.String)}.
   */
  public Optional<PerfumeIngredientInfo> findByPerfumeNameIgnoreCase(String perfumeName) {
    String queryString = "SELECT p FROM PerfumeIngredientInfo p WHERE UPPER(p.perfumeName) = UPPER(:perfumeName)";
    Query query = this.entityManager.createQuery(queryString);
    query.setParameter("perfumeName", perfumeName != null ? perfumeName.toUpperCase() : perfumeName);

    return Optional.ofNullable((PerfumeIngredientInfo) convertOne(query.getSingleResultOrNull(), false, PerfumeIngredientInfo.class));
  }

  /**
   * AOT generated implementation of {@link PerfumeIngredientInfoRepository#findByVerificationStatus(java.lang.String)}.
   */
  public List<PerfumeIngredientInfo> findByVerificationStatus(String verificationStatus) {
    String queryString = "SELECT p FROM PerfumeIngredientInfo p WHERE p.verificationStatus = :verificationStatus";
    Query query = this.entityManager.createQuery(queryString);
    query.setParameter("verificationStatus", verificationStatus);

    return (List<PerfumeIngredientInfo>) query.getResultList();
  }
}
