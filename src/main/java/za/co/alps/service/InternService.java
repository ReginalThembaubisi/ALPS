package za.co.alps.service;

import org.springframework.stereotype.Service;
import za.co.alps.entity.*;
import za.co.alps.entity.enums.AttendanceStatus;
import za.co.alps.repository.*;

import java.io.IOException;
import java.nio.file.*;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class InternService {

    private final ProgrammeLearnerRepository programmeLearnerRepository;
    private final RegisterRepository registerRepository;
    private final RegisterEntryRepository registerEntryRepository;

    public InternService(ProgrammeLearnerRepository programmeLearnerRepository,
                         RegisterRepository registerRepository,
                         RegisterEntryRepository registerEntryRepository) {
        this.programmeLearnerRepository = programmeLearnerRepository;
        this.registerRepository = registerRepository;
        this.registerEntryRepository = registerEntryRepository;
    }

    /** Returns all programmes this intern is enrolled in. */
    public List<Programme> getProgrammesForIntern(User intern) {
        return programmeLearnerRepository.findByUser(intern)
                .stream()
                .map(ProgrammeLearner::getProgramme)
                .collect(Collectors.toList());
    }

    /** Returns all registers for a given programme. */
    public List<Register> getRegistersForProgramme(Programme programme) {
        return registerRepository.findByProgramme(programme);
    }

    /**
     * Returns the intern's RegisterEntry for the given register, if one exists.
     */
    public Optional<RegisterEntry> getEntryForIntern(Register register, User intern) {
        return registerEntryRepository.findByRegisterAndLearner(register, intern);
    }

    /**
     * For each day where status == P and no signature exists, save the provided PNG
     * and update the register_entries record.
     *
     * @param register  the target register
     * @param intern    the authenticated intern
     * @param signatures map of day name (monday…friday) → raw PNG bytes; may be null for days not submitted
     */
    public void saveSignatures(Register register, User intern, Map<String, byte[]> signatures) throws IOException {
        RegisterEntry entry = registerEntryRepository
                .findByRegisterAndLearner(register, intern)
                .orElseThrow(() -> new RuntimeException("No register entry found for this intern."));

        Path sigDir = Paths.get("uploads", "registers",
                String.valueOf(register.getId()),
                String.valueOf(intern.getId()));
        Files.createDirectories(sigDir);

        for (Map.Entry<String, byte[]> sig : signatures.entrySet()) {
            String day = sig.getKey().toLowerCase();
            byte[] pngBytes = sig.getValue();
            if (pngBytes == null || pngBytes.length == 0) continue;

            Path sigFile = sigDir.resolve(day + "_signature.png");
            Files.write(sigFile, pngBytes, StandardOpenOption.CREATE, StandardOpenOption.TRUNCATE_EXISTING);
            String path = sigFile.toString();

            switch (day) {
                case "monday"    -> { if (entry.getMondayStatus() == AttendanceStatus.P && entry.getMondaySignaturePath() == null)    { entry.setMondaySignaturePath(path); } }
                case "tuesday"   -> { if (entry.getTuesdayStatus() == AttendanceStatus.P && entry.getTuesdaySignaturePath() == null)  { entry.setTuesdaySignaturePath(path); } }
                case "wednesday" -> { if (entry.getWednesdayStatus() == AttendanceStatus.P && entry.getWednesdaySignaturePath() == null) { entry.setWednesdaySignaturePath(path); } }
                case "thursday"  -> { if (entry.getThursdayStatus() == AttendanceStatus.P && entry.getThursdaySignaturePath() == null) { entry.setThursdaySignaturePath(path); } }
                case "friday"    -> { if (entry.getFridayStatus() == AttendanceStatus.P && entry.getFridaySignaturePath() == null)    { entry.setFridaySignaturePath(path); } }
                default -> { /* ignore unknown day names */ }
            }
        }

        registerEntryRepository.save(entry);
    }
}
