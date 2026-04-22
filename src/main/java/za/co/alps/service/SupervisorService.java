package za.co.alps.service;

import org.springframework.stereotype.Service;
import za.co.alps.entity.*;
import za.co.alps.repository.*;

import java.io.IOException;
import java.nio.file.*;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class SupervisorService {

    private final ProgrammeSupervisorRepository programmeSupervisorRepository;
    private final RegisterRepository registerRepository;
    private final RegisterEntryRepository registerEntryRepository;
    private final UserRepository userRepository;

    public SupervisorService(
            ProgrammeSupervisorRepository programmeSupervisorRepository,
            RegisterRepository registerRepository,
            RegisterEntryRepository registerEntryRepository,
            UserRepository userRepository) {
        this.programmeSupervisorRepository = programmeSupervisorRepository;
        this.registerRepository = registerRepository;
        this.registerEntryRepository = registerEntryRepository;
        this.userRepository = userRepository;
    }

    /** Returns all programmes this supervisor is assigned to. */
    public List<Programme> getProgrammesForSupervisor(User supervisor) {
        return programmeSupervisorRepository.findByUser(supervisor)
                .stream()
                .map(ProgrammeSupervisor::getProgramme)
                .collect(Collectors.toList());
    }

    /** Returns pending-verification registers for a specific programme. */
    public List<Register> getPendingRegisters(Programme programme) {
        return registerRepository.findPendingVerificationByProgramme(programme);
    }

    /** Returns total pending verification count across all supervisor programmes. */
    public long getTotalPendingCount(User supervisor) {
        List<Programme> programmes = getProgrammesForSupervisor(supervisor);
        if (programmes.isEmpty()) return 0;
        return registerRepository.countPendingVerificationByProgrammes(programmes);
    }

    /** Returns all register entries (learner rows) for a given register. */
    public List<RegisterEntry> getRegisterEntries(Register register) {
        return registerEntryRepository.findByRegister(register);
    }

    /**
     * Saves the supervisor signature as a PNG file, marks the register as verified,
     * sets verifiedBy and verifiedDate.
     *
     * @param register   the register to verify
     * @param supervisor the supervisor user
     * @param pngBytes   raw PNG bytes from the canvas
     */
    public void verifyRegister(Register register, User supervisor, byte[] pngBytes) throws IOException {
        // Store signature under uploads/signatures/register-{id}/supervisor.png
        Path sigDir = Paths.get("uploads", "signatures", "register-" + register.getId());
        Files.createDirectories(sigDir);
        Path sigFile = sigDir.resolve("supervisor.png");
        Files.write(sigFile, pngBytes, StandardOpenOption.CREATE, StandardOpenOption.TRUNCATE_EXISTING);

        register.setSupervisorSignaturePath(sigFile.toString());
        register.setIsVerified(true);
        register.setVerifiedBy(supervisor);
        register.setVerifiedDate(LocalDateTime.now());
        registerRepository.save(register);
    }
}
