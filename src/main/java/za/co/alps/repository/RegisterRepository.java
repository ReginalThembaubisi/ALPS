package za.co.alps.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import za.co.alps.entity.Programme;
import za.co.alps.entity.Register;

import java.util.List;

@Repository
public interface RegisterRepository extends JpaRepository<Register, Long> {

    List<Register> findByProgramme(Programme programme);

    /**
     * Registers where EVERY learner entry has at least one signature (has signed)
     * but the supervisor hasn't verified yet.
     * "All learners signed" = every register_entry for this register has at least one non-null signature path.
     */
    @Query("""
        SELECT r FROM Register r
        WHERE r.programme = :programme
          AND (r.isVerified IS NULL OR r.isVerified = false)
          AND NOT EXISTS (
              SELECT re FROM RegisterEntry re
              WHERE re.register = r
                AND re.mondaySignaturePath IS NULL
                AND re.tuesdaySignaturePath IS NULL
                AND re.wednesdaySignaturePath IS NULL
                AND re.thursdaySignaturePath IS NULL
                AND re.fridaySignaturePath IS NULL
          )
          AND EXISTS (
              SELECT re2 FROM RegisterEntry re2
              WHERE re2.register = r
          )
    """)
    List<Register> findPendingVerificationByProgramme(@Param("programme") Programme programme);

    @Query("""
        SELECT COUNT(r) FROM Register r
        WHERE r.programme IN :programmes
          AND (r.isVerified IS NULL OR r.isVerified = false)
          AND NOT EXISTS (
              SELECT re FROM RegisterEntry re
              WHERE re.register = r
                AND re.mondaySignaturePath IS NULL
                AND re.tuesdaySignaturePath IS NULL
                AND re.wednesdaySignaturePath IS NULL
                AND re.thursdaySignaturePath IS NULL
                AND re.fridaySignaturePath IS NULL
          )
          AND EXISTS (
              SELECT re2 FROM RegisterEntry re2
              WHERE re2.register = r
          )
    """)
    long countPendingVerificationByProgrammes(@Param("programmes") List<Programme> programmes);
}
