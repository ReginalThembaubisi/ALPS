package za.co.alps.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import za.co.alps.entity.ProgrammeSupervisor;
import za.co.alps.entity.Programme;
import za.co.alps.entity.User;

import java.util.List;
import java.util.Optional;

@Repository
public interface ProgrammeSupervisorRepository extends JpaRepository<ProgrammeSupervisor, Long> {
    List<ProgrammeSupervisor> findByUser(User user);
    List<ProgrammeSupervisor> findByProgramme(Programme programme);
    Optional<ProgrammeSupervisor> findByProgrammeAndUser(Programme programme, User user);
}
