package za.co.alps.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import za.co.alps.entity.Register;
import za.co.alps.entity.RegisterSendLog;

import java.util.List;

@Repository
public interface RegisterSendLogRepository extends JpaRepository<RegisterSendLog, Long> {
    List<RegisterSendLog> findByRegisterOrderBySentAtDesc(Register register);
}
