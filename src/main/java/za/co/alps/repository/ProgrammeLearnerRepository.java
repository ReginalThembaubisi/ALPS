package za.co.alps.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import za.co.alps.entity.Programme;
import za.co.alps.entity.ProgrammeLearner;
import za.co.alps.entity.User;

import java.util.List;
import java.util.Optional;

@Repository
public interface ProgrammeLearnerRepository extends JpaRepository<ProgrammeLearner, Long> {
    List<ProgrammeLearner> findByUser(User user);
    List<ProgrammeLearner> findByProgramme(Programme programme);
    Optional<ProgrammeLearner> findByProgrammeAndUser(Programme programme, User user);
}
