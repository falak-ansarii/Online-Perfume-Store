package com.onlineperfumehub.repository;
import com.onlineperfumehub.entity.CustomHamperRequest;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
public interface CustomHamperRequestRepository extends JpaRepository<CustomHamperRequest, Long> {
    List<CustomHamperRequest> findAllByOrderByCreatedAtDesc();
}
