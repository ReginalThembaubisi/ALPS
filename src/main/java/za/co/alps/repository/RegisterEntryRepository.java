package za.co.alps.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import za.co.alps.entity.Register;
import za.co.alps.entity.RegisterEntry;
import za.co.alps.entity.User;

import java.util.List;
import java.util.Optional;

@Repository
public interface RegisterEntryRepository extends JpaRepository<RegisterEntry, Long> {
    List<RegisterEntry> findByRegister(Register register);
    Optional<RegisterEntry> findByRegisterAndLearner(Register register, User learner);
}
