package za.co.alps.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import za.co.alps.entity.Programme;

import za.co.alps.entity.enums.ProgrammeStatus;
import za.co.alps.entity.enums.ProgrammeType;
import java.util.List;

@Repository
public interface ProgrammeRepository extends JpaRepository<Programme, Long> {
    List<Programme> findByType(ProgrammeType type);
    List<Programme> findByStatus(ProgrammeStatus status);
    List<Programme> findByTypeAndStatus(ProgrammeType type, ProgrammeStatus status);
}
