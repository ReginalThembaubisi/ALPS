package za.co.alps.service;

import com.itextpdf.io.image.ImageDataFactory;
import com.itextpdf.kernel.colors.ColorConstants;
import com.itextpdf.kernel.colors.DeviceRgb;
import com.itextpdf.kernel.font.PdfFont;
import com.itextpdf.kernel.font.PdfFontFactory;
import com.itextpdf.kernel.geom.PageSize;
import com.itextpdf.kernel.pdf.PdfDocument;
import com.itextpdf.kernel.pdf.PdfWriter;
import com.itextpdf.layout.Document;
import com.itextpdf.layout.borders.Border;
import com.itextpdf.layout.borders.SolidBorder;
import com.itextpdf.layout.element.*;
import com.itextpdf.layout.properties.HorizontalAlignment;
import com.itextpdf.layout.properties.TextAlignment;
import com.itextpdf.layout.properties.UnitValue;
import com.itextpdf.layout.properties.VerticalAlignment;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import za.co.alps.entity.*;
import za.co.alps.entity.enums.AttendanceStatus;
import za.co.alps.repository.RegisterEntryRepository;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;

@Service
public class PdfService {

    private final RegisterEntryRepository registerEntryRepository;

    @Value("${file.upload-dir:uploads}")
    private String uploadDir;

    // ── Adom Technologies brand colours ──────────────────────────────────────
    private static final DeviceRgb NAVY      = new DeviceRgb(28,  57, 112);
    private static final DeviceRgb BLUE      = new DeviceRgb(52, 100, 180);
    private static final DeviceRgb LIGHT_ROW = new DeviceRgb(232, 240, 254);
    private static final DeviceRgb BORDER_C  = new DeviceRgb(180, 198, 231);
    private static final DeviceRgb LEGEND_BG = new DeviceRgb(214, 227, 248);

    private static final DateTimeFormatter DATE_LONG = DateTimeFormatter.ofPattern("dd MMMM yyyy");
    private static final DateTimeFormatter DATE_SHORT = DateTimeFormatter.ofPattern("dd/MM");
    private static final String[] MONTH_NAMES = {
        "", "JANUARY","FEBRUARY","MARCH","APRIL","MAY","JUNE",
        "JULY","AUGUST","SEPTEMBER","OCTOBER","NOVEMBER","DECEMBER"
    };

    public PdfService(RegisterEntryRepository registerEntryRepository) {
        this.registerEntryRepository = registerEntryRepository;
    }

    // ─────────────────────────────────────────────────────────────────────────
    // Public entry point
    // ─────────────────────────────────────────────────────────────────────────

    public byte[] generateRegisterPdf(Register register) throws IOException {
        Programme prog    = register.getProgramme();
        List<RegisterEntry> entries = registerEntryRepository.findByRegister(register);

        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        PdfWriter   writer = new PdfWriter(baos);
        PdfDocument pdf    = new PdfDocument(writer);

        // A4 Landscape — fits all 12 columns comfortably
        Document doc = new Document(pdf, PageSize.A4.rotate());
        doc.setMargins(22, 22, 22, 22);

        PdfFont bold   = PdfFontFactory.createFont(com.itextpdf.io.font.constants.StandardFonts.HELVETICA_BOLD);
        PdfFont normal = PdfFontFactory.createFont(com.itextpdf.io.font.constants.StandardFonts.HELVETICA);
        PdfFont small  = normal; // reuse — font size set per paragraph

        // ── Sections ────────────────────────────────────────────────────────
        addHeader(doc, bold, normal);
        addProgrammeDetails(doc, prog, bold, normal);
        addMonthRow(doc, register, bold);
        addAttendanceTable(doc, register, entries, bold, normal);
        addVerifiedBySection(doc, register, bold, normal);
        addLegend(doc, bold, normal);

        doc.close();
        return baos.toByteArray();
    }

    // ─────────────────────────────────────────────────────────────────────────
    // 1. Header
    // ─────────────────────────────────────────────────────────────────────────

    private void addHeader(Document doc, PdfFont bold, PdfFont normal) throws IOException {
        Table hdr = new Table(UnitValue.createPercentArray(new float[]{20, 60, 20}))
                .useAllAvailableWidth().setBorder(Border.NO_BORDER);

        // Left: logo
        Cell logoCell = new Cell().setBorder(Border.NO_BORDER)
                .setVerticalAlignment(VerticalAlignment.MIDDLE);
        Path logoPath = Paths.get(uploadDir, "logo.png");
        if (Files.exists(logoPath)) {
            logoCell.add(new Image(ImageDataFactory.create(logoPath.toString()))
                    .setHeight(48).setAutoScaleWidth(true));
        } else {
            logoCell.add(new Paragraph("ADOM\nTECHNOLOGIES")
                    .setFont(bold).setFontSize(10).setFontColor(NAVY));
        }
        hdr.addCell(logoCell);

        // Centre: title
        Cell titleCell = new Cell().setBorder(Border.NO_BORDER)
                .setTextAlignment(TextAlignment.CENTER)
                .setVerticalAlignment(VerticalAlignment.MIDDLE);
        titleCell.add(new Paragraph("LEARNERS ATTENDANCE REGISTER")
                .setFont(bold).setFontSize(14).setFontColor(NAVY).setMarginBottom(2));
        titleCell.add(new Paragraph("Adom Technologies – ALPS System")
                .setFont(normal).setFontSize(8).setFontColor(new DeviceRgb(90, 90, 90)));
        hdr.addCell(titleCell);

        hdr.addCell(new Cell().setBorder(Border.NO_BORDER));
        doc.add(hdr);
        doc.add(spacer(4));
    }

    // ─────────────────────────────────────────────────────────────────────────
    // 2. Programme details — 4 columns: label | value | label | value
    // ─────────────────────────────────────────────────────────────────────────

    private void addProgrammeDetails(Document doc, Programme prog, PdfFont bold, PdfFont normal) {
        Table t = new Table(UnitValue.createPercentArray(new float[]{16, 34, 18, 32}))
                .useAllAvailableWidth()
                .setBorder(new SolidBorder(BORDER_C, 0.5f))
                .setMarginBottom(3);

        t.addHeaderCell(hdrSpan("PROGRAMME DETAILS", bold, 4));

        Object[][] rows = {
            {"Company Name",             safe(prog.getCompanyName()),
             "Qualification ID",          safe(prog.getQualificationId())},
            {"Host Employer",             safe(prog.getHostEmployer()),
             "Qualification Title",       safe(prog.getQualificationTitle())},
            {"Contract No",              safe(prog.getContractNo()),
             "NQF Level",                 safe(prog.getNqfLevel())},
            {"Training Provider",         safe(prog.getTrainingProvider()),
             "Total Learners Approved",   safe(prog.getTotalLearnersApproved())},
            {"Programme Description",     safe(prog.getProgrammeDescription()),
             "Number of Terminations",    safe(prog.getNumberOfTerminations())},
            {"Programme Start Date",      fmtDate(prog.getStartDate()),
             "Current No. of Learners",   safe(prog.getCurrentLearners())},
            {"Programme End Date",        fmtDate(prog.getEndDate()),
             "",                          ""},
        };

        boolean shade = false;
        for (Object[] row : rows) {
            DeviceRgb bg = shade ? LIGHT_ROW : null;
            t.addCell(lbl(row[0].toString(), bold, bg));
            t.addCell(val(row[1].toString(), normal, bg));
            t.addCell(lbl(row[2].toString(), bold, bg));
            t.addCell(val(row[3].toString(), normal, bg));
            shade = !shade;
        }
        doc.add(t);
    }

    // ─────────────────────────────────────────────────────────────────────────
    // 3. Month row
    // ─────────────────────────────────────────────────────────────────────────

    private void addMonthRow(Document doc, Register register, PdfFont bold) {
        int m = register.getMonth() != null ? register.getMonth() : 0;
        String mn = (m >= 1 && m <= 12) ? MONTH_NAMES[m] : String.valueOf(m);
        String yr = register.getYear() != null ? String.valueOf(register.getYear()) : "";

        Table t = new Table(new float[]{1}).useAllAvailableWidth().setMarginBottom(2);
        t.addCell(new Cell()
                .add(new Paragraph("MONTH:  " + mn + "   " + yr)
                        .setFont(bold).setFontSize(9).setFontColor(ColorConstants.WHITE))
                .setBackgroundColor(BLUE).setPadding(5)
                .setBorder(new SolidBorder(BORDER_C, 0.5f)));
        doc.add(t);
    }

    // ─────────────────────────────────────────────────────────────────────────
    // 4+5. Attendance table
    // ─────────────────────────────────────────────────────────────────────────

    private void addAttendanceTable(Document doc, Register register,
                                    List<RegisterEntry> entries,
                                    PdfFont bold, PdfFont normal) {

        // Column widths (sum ≈ 100): NO | Name | Surname | ID | Mon | Tue | Wed | Thu | Fri | Present | Absent | Stipend
        float[] cw = {3.5f, 11, 11, 10, 9.5f, 9.5f, 9.5f, 9.5f, 9.5f, 6, 6, 9};
        Table t = new Table(UnitValue.createPercentArray(cw))
                .useAllAvailableWidth()
                .setBorder(new SolidBorder(BORDER_C, 0.5f))
                .setMarginBottom(5);

        // Build day dates from weekStartDate
        LocalDate[] dayDates = buildDayDates(register.getWeekStartDate());
        String[] dayNames = {"Monday", "Tuesday", "Wednesday", "Thursday", "Friday"};

        // ── Column headers ───────────────────────────────────────────────────
        for (String h : new String[]{"NO", "Learner Name", "Learner Surname", "ID Number"}) {
            t.addHeaderCell(colHdr(h, bold));
        }
        for (int d = 0; d < 5; d++) {
            String label = dayNames[d] + (dayDates[d] != null ? "\n" + dayDates[d].format(DATE_SHORT) : "");
            t.addHeaderCell(colHdr(label, bold));
        }
        t.addHeaderCell(colHdr("Days\nPresent", bold));
        t.addHeaderCell(colHdr("Days\nAbsent",  bold));
        t.addHeaderCell(colHdr("Stipend (R)",   bold));

        // ── Learner rows ─────────────────────────────────────────────────────
        boolean shade = false;
        int rowNum = 1;
        for (RegisterEntry e : entries) {
            DeviceRgb bg = shade ? LIGHT_ROW : null;
            t.addCell(dc(String.valueOf(rowNum++), normal, bg, TextAlignment.CENTER));
            t.addCell(dc(safe(e.getLearner().getFirstName()), normal, bg, TextAlignment.LEFT));
            t.addCell(dc(safe(e.getLearner().getLastName()),  normal, bg, TextAlignment.LEFT));
            t.addCell(dc("",                                  normal, bg, TextAlignment.CENTER));

            AttendanceStatus[] stats = { e.getMondayStatus(), e.getTuesdayStatus(),
                    e.getWednesdayStatus(), e.getThursdayStatus(), e.getFridayStatus() };
            String[] sigs = { e.getMondaySignaturePath(), e.getTuesdaySignaturePath(),
                    e.getWednesdaySignaturePath(), e.getThursdaySignaturePath(), e.getFridaySignaturePath() };

            for (int d = 0; d < 5; d++) {
                t.addCell(dayCell(stats[d], sigs[d], normal, bg));
            }

            t.addCell(dc(safe(e.getTotalDaysAttended()), bold,   bg, TextAlignment.CENTER));
            t.addCell(dc(safe(e.getTotalDaysAbsent()),   normal, bg, TextAlignment.CENTER));
            String stipend = e.getStipendToReceive() != null
                    ? "R " + e.getStipendToReceive().toPlainString() : "—";
            t.addCell(dc(stipend, normal, bg, TextAlignment.RIGHT));
            shade = !shade;
        }

        if (entries.isEmpty()) {
            t.addCell(new Cell(1, 12)
                    .add(new Paragraph("No learner entries found.")
                            .setFont(normal).setFontSize(8).setFontColor(ColorConstants.GRAY))
                    .setPadding(8).setBorder(new SolidBorder(BORDER_C, 0.3f)));
        }

        doc.add(t);
    }

    // ─────────────────────────────────────────────────────────────────────────
    // 6. Verified By Entity
    // ─────────────────────────────────────────────────────────────────────────

    private void addVerifiedBySection(Document doc, Register register,
                                       PdfFont bold, PdfFont normal) throws IOException {
        doc.add(new Paragraph("VERIFIED BY ENTITY")
                .setFont(bold).setFontSize(9).setFontColor(NAVY)
                .setMarginBottom(3));

        Table t = new Table(UnitValue.createPercentArray(new float[]{22, 22, 40, 16}))
                .useAllAvailableWidth()
                .setBorder(new SolidBorder(BORDER_C, 0.5f))
                .setMarginBottom(6);

        t.addHeaderCell(hdrSpan("Name",      bold, 1));
        t.addHeaderCell(hdrSpan("Surname",   bold, 1));
        t.addHeaderCell(hdrSpan("Signature", bold, 1));
        t.addHeaderCell(hdrSpan("Date",      bold, 1));

        String first = "", last = "", dateStr = "";
        if (register.getVerifiedBy() != null) {
            first = safe(register.getVerifiedBy().getFirstName());
            last  = safe(register.getVerifiedBy().getLastName());
        }
        if (register.getVerifiedDate() != null) {
            dateStr = register.getVerifiedDate().toLocalDate().format(DATE_LONG);
        }

        t.addCell(dc(first,   normal, null, TextAlignment.LEFT));
        t.addCell(dc(last,    normal, null, TextAlignment.LEFT));

        // Signature image cell
        Cell sigCell = new Cell().setPadding(3).setBorder(new SolidBorder(BORDER_C, 0.3f))
                .setMinHeight(40);
        String sp = register.getSupervisorSignaturePath();
        if (sp != null && !sp.isBlank()) {
            Path p = resolveUpload(sp);
            if (Files.exists(p)) {
                sigCell.add(new Image(ImageDataFactory.create(p.toString()))
                        .setMaxHeight(38).setAutoScaleWidth(true));
            } else {
                sigCell.add(new Paragraph("(signature not found)")
                        .setFont(normal).setFontSize(7).setFontColor(ColorConstants.GRAY));
            }
        } else {
            sigCell.add(new Paragraph("Not yet verified")
                    .setFont(normal).setFontSize(7).setFontColor(ColorConstants.GRAY));
        }
        t.addCell(sigCell);
        t.addCell(dc(dateStr, normal, null, TextAlignment.CENTER));

        doc.add(t);
    }

    // ─────────────────────────────────────────────────────────────────────────
    // 7. Legend (bottom-right)
    // ─────────────────────────────────────────────────────────────────────────

    private void addLegend(Document doc, PdfFont bold, PdfFont normal) {
        String[][] codes = {
            {"P",  "Present"},        {"S",  "Sick Leave"},
            {"PH", "Public Holiday"}, {"L",  "Leave"},
            {"A",  "Absent"},         {"C",  "Compassionate Leave"},
            {"T",  "Training"},
        };

        Table wrapper = new Table(UnitValue.createPercentArray(new float[]{62, 38}))
                .useAllAvailableWidth().setBorder(Border.NO_BORDER);
        wrapper.addCell(new Cell().setBorder(Border.NO_BORDER)); // spacer

        Table leg = new Table(UnitValue.createPercentArray(new float[]{18, 82}))
                .useAllAvailableWidth().setBorder(new SolidBorder(BORDER_C, 0.5f));
        leg.addHeaderCell(hdrSpan("Code", bold, 1));
        leg.addHeaderCell(hdrSpan("Meaning", bold, 1));

        boolean shade = false;
        for (String[] row : codes) {
            DeviceRgb bg = shade ? LEGEND_BG : null;
            leg.addCell(new Cell()
                    .add(new Paragraph(row[0]).setFont(bold).setFontSize(7.5f))
                    .setPadding(2.5f).setBorder(new SolidBorder(BORDER_C, 0.3f))
                    .setTextAlignment(TextAlignment.CENTER)
                    .setBackgroundColor(bg != null ? bg : ColorConstants.WHITE));
            leg.addCell(new Cell()
                    .add(new Paragraph(row[1]).setFont(normal).setFontSize(7.5f))
                    .setPadding(2.5f).setBorder(new SolidBorder(BORDER_C, 0.3f))
                    .setBackgroundColor(bg != null ? bg : ColorConstants.WHITE));
            shade = !shade;
        }

        wrapper.addCell(new Cell().add(leg).setBorder(Border.NO_BORDER));
        doc.add(wrapper);
    }

    // ─────────────────────────────────────────────────────────────────────────
    // Cell / helper factory methods
    // ─────────────────────────────────────────────────────────────────────────

    private Cell hdrSpan(String text, PdfFont bold, int colspan) {
        return new Cell(1, colspan)
                .add(new Paragraph(text).setFont(bold).setFontSize(8.5f).setFontColor(ColorConstants.WHITE))
                .setBackgroundColor(NAVY).setPadding(4)
                .setTextAlignment(TextAlignment.CENTER)
                .setBorder(new SolidBorder(BORDER_C, 0.5f));
    }

    private Cell colHdr(String text, PdfFont bold) {
        return new Cell()
                .add(new Paragraph(text).setFont(bold).setFontSize(7f).setFontColor(ColorConstants.WHITE))
                .setBackgroundColor(BLUE).setPadding(3)
                .setTextAlignment(TextAlignment.CENTER)
                .setVerticalAlignment(VerticalAlignment.MIDDLE)
                .setBorder(new SolidBorder(BORDER_C, 0.5f));
    }

    private Cell lbl(String text, PdfFont bold, DeviceRgb bg) {
        Cell c = new Cell()
                .add(new Paragraph(text).setFont(bold).setFontSize(7.5f))
                .setPadding(3).setBorder(new SolidBorder(BORDER_C, 0.3f));
        if (bg != null) c.setBackgroundColor(bg);
        return c;
    }

    private Cell val(String text, PdfFont normal, DeviceRgb bg) {
        Cell c = new Cell()
                .add(new Paragraph(text == null ? "" : text).setFont(normal).setFontSize(7.5f))
                .setPadding(3).setBorder(new SolidBorder(BORDER_C, 0.3f));
        if (bg != null) c.setBackgroundColor(bg);
        return c;
    }

    private Cell dc(String text, PdfFont font, DeviceRgb bg, TextAlignment align) {
        Cell c = new Cell()
                .add(new Paragraph(text == null ? "" : text).setFont(font).setFontSize(7.5f))
                .setPadding(2.5f).setBorder(new SolidBorder(BORDER_C, 0.3f))
                .setTextAlignment(align).setVerticalAlignment(VerticalAlignment.MIDDLE);
        if (bg != null) c.setBackgroundColor(bg);
        return c;
    }

    private Cell dayCell(AttendanceStatus status, String sigPath,
                          PdfFont normal, DeviceRgb bg) {
        Cell cell = new Cell().setPadding(2).setBorder(new SolidBorder(BORDER_C, 0.3f))
                .setVerticalAlignment(VerticalAlignment.TOP);
        if (bg != null) cell.setBackgroundColor(bg);

        String code = status != null ? status.name() : "—";
        cell.add(new Paragraph(code).setFont(normal).setFontSize(7.5f)
                .setTextAlignment(TextAlignment.CENTER).setMarginBottom(1));

        if (sigPath != null && !sigPath.isBlank()) {
            try {
                Path p = resolveUpload(sigPath);
                if (Files.exists(p)) {
                    cell.add(new Image(ImageDataFactory.create(p.toString()))
                            .setMaxHeight(22).setAutoScaleWidth(true)
                            .setHorizontalAlignment(HorizontalAlignment.CENTER));
                }
            } catch (Exception ignored) {}
        }
        return cell;
    }

    // ─────────────────────────────────────────────────────────────────────────
    // Utilities
    // ─────────────────────────────────────────────────────────────────────────

    private LocalDate[] buildDayDates(LocalDate start) {
        LocalDate[] dates = new LocalDate[5];
        if (start != null) for (int i = 0; i < 5; i++) dates[i] = start.plusDays(i);
        return dates;
    }

    private Path resolveUpload(String relPath) {
        String stripped = relPath.replaceFirst("^uploads[/\\\\]", "");
        return Paths.get(uploadDir, stripped);
    }

    private Paragraph spacer(float height) {
        return new Paragraph("").setMarginTop(0).setMarginBottom(height);
    }

    private String safe(Object v)      { return v != null ? v.toString() : ""; }
    private String fmtDate(LocalDate d){ return d != null ? d.format(DATE_LONG) : ""; }
}
