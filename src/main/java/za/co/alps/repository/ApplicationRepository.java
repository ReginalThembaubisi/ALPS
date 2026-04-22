package za.co.alps.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import za.co.alps.entity.Application;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import za.co.alps.entity.enums.ApplicationStatus;

import java.util.List;
import java.util.Optional;

@Repository
public interface ApplicationRepository extends JpaRepository<Application, Long> {
    Page<Application> findByStatus(ApplicationStatus status, Pageable pageable);
    List<Application> findByStatus(ApplicationStatus status);
    Optional<Application> findByEmail(String email);
    List<Application> findByFirstNameContainingIgnoreCaseOrLastNameContainingIgnoreCaseOrEmailContainingIgnoreCase(
            String firstName, String lastName, String email);
}
