package com.deloitte.jdconverter.service;

import com.deloitte.jdconverter.model.JdData;
import org.apache.poi.openxml4j.exceptions.InvalidFormatException;
import org.apache.poi.util.Units;
import org.apache.poi.wp.usermodel.HeaderFooterType;
import org.apache.poi.xwpf.usermodel.*;
import org.openxmlformats.schemas.wordprocessingml.x2006.main.*;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Service;

import java.io.*;
import java.math.BigInteger;
import java.util.List;

@Service
public class DocxGenerationService {

    // ── Deloitte brand colours ────────────────────────────────────────────────
    /** Deloitte primary green – used for tagline, heading text */
    private static final String GREEN  = "638E1B";
    /** Footer rule colour (slightly darker green) */
    private static final String GREEN_RULE = "86BC25";
    private static final String BLACK  = "000000";
    private static final String GREY   = "595959";   // body text
    private static final String WHITE  = "FFFFFF";

    // ── Typography ────────────────────────────────────────────────────────────
    private static final String FONT   = "Verdana";

    // ── Twip / DXA helpers ───────────────────────────────────────────────────
    /** 1 inch = 1440 twips */
    private static final int INCH = 1440;

    // ── Page dimensions (A4 in DXA) ──────────────────────────────────────────
    private static final int PAGE_W = 11906;
    private static final int PAGE_H = 16838;
    private static final int MARGIN_TOP    = 2157;  // matches sample
    private static final int MARGIN_RIGHT  = 1375;
    private static final int MARGIN_BOTTOM = 1650;
    private static final int MARGIN_LEFT   = 1440;

    // ── Numbering abstract/concrete IDs ──────────────────────────────────────
    private static final int BULLET_ABSTRACT_ID  = 1;
    private static final int BULLET_NUM_ID       = 1;

    // ══════════════════════════════════════════════════════════════════════════
    //  PUBLIC ENTRY POINT
    // ══════════════════════════════════════════════════════════════════════════

    public byte[] generateDeloitteJd(JdData data) throws IOException {
        try (XWPFDocument doc = new XWPFDocument()) {

            // 1. Page setup (A4, margins)
            setupPage(doc);

            // 2. Bullet numbering definition
            setupNumbering(doc);

            // 3. Paragraph styles (Heading1 in Deloitte green)
            setupStyles(doc);

            // 4. Repeating page header (logo + breadcrumb)
            addPageHeader(doc, data);

            // ── Document body ────────────────────────────────────────────────

            // "Your potential, unleashed."
            addTagline(doc);

            // Intro paragraphs
            addBody(doc,
                    "India\u2019s impact on the global economy has increased at an exponential rate "
                            + "and Deloitte presents an opportunity to unleash and realize your potential "
                            + "amongst cutting edge leaders, and organizations shaping the future of the "
                            + "region, and indeed, the world beyond.");
            addSpacer(doc);
            addBody(doc,
                    "At Deloitte, bring your whole self to work, every day. Combine that with our "
                            + "drive to propel with purpose and you have the perfect playground to "
                            + "collaborate, innovate, grow, and make an impact that matters.");
            addSpacer(doc);

            // THE TEAM
            addHeading1(doc, "The Team");
            addBody(doc, buildTeamDescription(data));
            addSpacer(doc);

            // YOUR WORK PROFILE
            addHeading1(doc, "Your work profile");
            addWorkProfileIntro(doc, data);
            if (isNotBlank(data.getRoleDescription())) {
                addSpacer(doc);
                addBody(doc, data.getRoleDescription());
            }
            addSpacer(doc);

            // KEY RESPONSIBILITIES
            addBoldLabel(doc, "Key Responsibilities:");
            addBullets(doc, data.getResponsibilities());
            addSpacer(doc);

            // AS A PROSPECTIVE CANDIDATE
            addBoldLabel(doc, "As a prospective candidate, you should possess:");
            addBullets(doc, data.getDesiredQualifications());
            addSpacer(doc);

            // DESIRED QUALIFICATIONS
            addHeading1(doc, "Desired qualifications");
            if (isNotBlank(data.getExperience())) {
                addBullet(doc, "Total experience \u2013 " + data.getExperience());
            }
            if (isNotBlank(data.getEducation())) {
                addBullet(doc, data.getEducation());
            }
            if (data.getCertifications() != null) {
                for (String cert : data.getCertifications()) {
                    addBullet(doc, cert);
                }
            }
            addSpacer(doc);

            // LOCATION
            addHeading1(doc, "Location and way of working.");
            String loc = isNotBlank(data.getLocation()) ? data.getLocation() : "PAN India";
            String wow = isNotBlank(data.getWayOfWorking()) ? data.getWayOfWorking() : "Hybrid";
            addBody(doc, "Base location: " + loc);
            addBullet(doc, wow + " is our default way of working. "
                    + "Each domain has customized the hybrid approach to their unique needs.");
            addSpacer(doc);

            // YOUR ROLE AS A …
            String roleTitle = isNotBlank(data.getRoleTitle()) ? data.getRoleTitle() : "Professional";
            addHeading1(doc, "Your role as a " + roleTitle);
            addBody(doc,
                    "We expect our people to embrace and live our purpose by challenging themselves "
                            + "to identify issues that are most important for our clients, our people, and "
                            + "for society.");
            addSpacer(doc);
            addBody(doc,
                    "In addition to living our purpose, professionals across our organization must "
                            + "strive to be:");

            String[] traits = {
                    "Inspiring - Leading with integrity to build inclusion and motivation.",
                    "Committed to creating purpose - Creating a sense of vision and purpose.",
                    "Agile - Achieving high-quality results through collaboration and Team unity.",
                    "Skilled at building diverse capability - Developing diverse capabilities for the future.",
                    "Persuasive / Influencing - Persuading and influencing stakeholders.",
                    "Collaborating - Partnering to build new solutions.",
                    "Delivering value - Showing commercial acumen.",
                    "Committed to expanding business - Leveraging new business opportunities.",
                    "Analytical Acumen - Leveraging data to recommend impactful approach and solutions "
                            + "through the power of analysis and visualization.",
                    "Effective communication \u2013 Must be well abled to have well-structured and "
                            + "well-articulated conversations to achieve win-win possibilities.",
                    "Engagement Management / Delivery Excellence - Effectively managing engagement(s) "
                            + "to ensure timely and proactive execution as well as course correction for "
                            + "the success of engagement(s)",
                    "Managing change - Responding to changing environment with resilience",
                    "Managing Quality & Risk - Delivering high quality results and mitigating risks "
                            + "with utmost integrity and precision",
                    "Strategic Thinking & Problem Solving - Applying strategic mindset to solve "
                            + "business issues and complex problems.",
                    "Tech Savvy - Leveraging ethical technology practices to deliver high impact for "
                            + "clients and for Deloitte.",
                    "Empathetic leadership and inclusivity - creating a safe and thriving environment "
                            + "where everyone\u2019s valued for who they are, use empathy to understand "
                            + "others to adapt our behaviors and attitudes to become more inclusive."
            };
            for (String trait : traits) {
                addBullet(doc, trait);
            }

            // FOOTER LINE
            addFooter(doc);

            ByteArrayOutputStream out = new ByteArrayOutputStream();
            doc.write(out);
            return out.toByteArray();
        }
    }

    // ══════════════════════════════════════════════════════════════════════════
    //  PAGE / DOCUMENT SETUP
    // ══════════════════════════════════════════════════════════════════════════

    private void setupPage(XWPFDocument doc) {
        CTBody body = doc.getDocument().getBody();
        CTSectPr sectPr = body.isSetSectPr() ? body.getSectPr() : body.addNewSectPr();

        // Page size (A4)
        CTPageSz pgSz = sectPr.isSetPgSz() ? sectPr.getPgSz() : sectPr.addNewPgSz();
        pgSz.setW(BigInteger.valueOf(PAGE_W));
        pgSz.setH(BigInteger.valueOf(PAGE_H));

        // Margins – match the sample template
        CTPageMar mar = sectPr.isSetPgMar() ? sectPr.getPgMar() : sectPr.addNewPgMar();
        mar.setTop(BigInteger.valueOf(MARGIN_TOP));
        mar.setRight(BigInteger.valueOf(MARGIN_RIGHT));
        mar.setBottom(BigInteger.valueOf(MARGIN_BOTTOM));
        mar.setLeft(BigInteger.valueOf(MARGIN_LEFT));
        mar.setHeader(BigInteger.valueOf(708));
        mar.setFooter(BigInteger.valueOf(720));
        mar.setGutter(BigInteger.ZERO);
    }

    /**
     * Adds a "bullet" numbering definition to the document so we can use
     * real OOXML lists instead of manual bullet characters.
     */
    private void setupNumbering(XWPFDocument doc) throws IOException {
        XWPFNumbering numbering = doc.createNumbering();

        // Abstract numbering
        CTAbstractNum abstractNum = CTAbstractNum.Factory.newInstance();
        abstractNum.setAbstractNumId(BigInteger.valueOf(BULLET_ABSTRACT_ID));

        CTLvl lvl = abstractNum.addNewLvl();
        lvl.setIlvl(BigInteger.ZERO);
        lvl.addNewNumFmt().setVal(STNumberFormat.BULLET);
        lvl.addNewLvlText().setVal("\u2022");  // • character
        lvl.addNewStart().setVal(BigInteger.ONE);

        CTPPrGeneral pPr = lvl.addNewPPr();
        CTInd ind = pPr.addNewInd();
        ind.setLeft(BigInteger.valueOf(720));
        ind.setHanging(BigInteger.valueOf(360));

        CTRPr rPr = lvl.addNewRPr();
        CTFonts fonts = rPr.addNewRFonts();
        fonts.setAscii(FONT);
        fonts.setHAnsi(FONT);

        XWPFAbstractNum xwpfAbstractNum = new XWPFAbstractNum(abstractNum);
        BigInteger abstractId = numbering.addAbstractNum(xwpfAbstractNum);
        numbering.addNum(abstractId);  // Creates numId=1
    }

    private void setupStyles(XWPFDocument doc) {
        // Heading1 – matches sample: Verdana 9pt bold green #638E1B
        // The style is used for section headings (The Team, Your work profile, etc.)
        XWPFStyles styles = doc.createStyles();

        // We rely on inline run formatting for section headings rather than
        // re-declaring the entire built-in Heading1 style, because XWPFStyles
        // in older POI versions can conflict with existing defaults.
        // Section heading formatting is applied directly in addHeading1().
    }

    private void addPageHeader(XWPFDocument doc, JdData data) throws IOException {
        XWPFHeader header = doc.createHeader(HeaderFooterType.DEFAULT);

        // ── Line 1: Deloitte logo ─────────────────────────────────────────────
        XWPFParagraph logoPara = header.createParagraph();
        logoPara.setAlignment(ParagraphAlignment.LEFT);
        setParaSpacing(logoPara, 0, 80);
        XWPFRun logoRun = logoPara.createRun();

        InputStream logoStream = getDeloitteLogoStream();
        if (logoStream != null) {
            try {
                // 1.32" wide × 0.25" tall – exact dimensions from sample template
                int widthEMU  = 1205052;
                int heightEMU = 225425;
                logoRun.addPicture(
                        logoStream,
                        XWPFDocument.PICTURE_TYPE_PNG,
                        "deloitte_logo.png",
                        widthEMU,
                        heightEMU
                );
            } catch (InvalidFormatException e) {
                // Fallback: text logo if image fails
                addTextLogo(logoPara);
            } finally {
                logoStream.close();
            }
        } else {
            // No image on classpath – render text fallback
            addTextLogo(logoPara);
        }

        // ── Line 2: Breadcrumb ────────────────────────────────────────────────
        XWPFParagraph breadcrumb = header.createParagraph();
        breadcrumb.setAlignment(ParagraphAlignment.CENTER);
        setParaSpacing(breadcrumb, 80, 80);

        String breadcrumbText = buildBreadcrumb(data);
        XWPFRun bcRun = breadcrumb.createRun();
        bcRun.setText(breadcrumbText);
        bcRun.setFontFamily(FONT);
        bcRun.setFontSize(14);
        bcRun.setColor(BLACK);

        // ── Same header on first page too ─────────────────────────────────────
        XWPFHeader firstHeader = doc.createHeader(HeaderFooterType.FIRST);
        XWPFParagraph firstLogoPara = firstHeader.createParagraph();
        firstLogoPara.setAlignment(ParagraphAlignment.LEFT);
        setParaSpacing(firstLogoPara, 0, 80);
        XWPFRun firstLogoRun = firstLogoPara.createRun();

        InputStream logoStream2 = getDeloitteLogoStream();
        if (logoStream2 != null) {
            try {
                firstLogoRun.addPicture(logoStream2,
                        XWPFDocument.PICTURE_TYPE_PNG,
                        "deloitte_logo.png", 1205052, 225425);
            } catch (InvalidFormatException e) {
                addTextLogo(firstLogoPara);
            } finally {
                logoStream2.close();
            }
        } else {
            addTextLogo(firstLogoPara);
        }

        XWPFParagraph firstBreadcrumb = firstHeader.createParagraph();
        firstBreadcrumb.setAlignment(ParagraphAlignment.CENTER);
        setParaSpacing(firstBreadcrumb, 80, 80);
        XWPFRun fbcRun = firstBreadcrumb.createRun();
        fbcRun.setText(breadcrumbText);
        fbcRun.setFontFamily(FONT);
        fbcRun.setFontSize(14);
        fbcRun.setColor(BLACK);

        // Tell sectPr to use the same header on first page
        CTBody ctBody = doc.getDocument().getBody();
        CTSectPr sectPr = ctBody.isSetSectPr() ? ctBody.getSectPr() : ctBody.addNewSectPr();
        CTOnOff titlePage = sectPr.addNewTitlePg();
    }

    /**
     * Text fallback when the logo PNG is not on the classpath.
     * Renders "Deloitte." in large black bold Verdana (close approximation).
     */
    private void addTextLogo(XWPFParagraph para) {
        XWPFRun run = para.createRun();
        run.setText("Deloitte.");
        run.setFontFamily(FONT);
        run.setFontSize(26);
        run.setBold(true);
        run.setColor(BLACK);
    }

    /**
     * Attempts to load the Deloitte logo PNG.
     * Priority:
     *   1. Classpath resource: /static/images/deloitte_logo.png
     *   2. File system fallback at the same path (for dev/test)
     */
    private InputStream getDeloitteLogoStream() {
        // Try Spring classpath resource first
        try {
            ClassPathResource res = new ClassPathResource("static/images/deloitte_logo.png");
            if (res.exists()) {
                return res.getInputStream();
            }
        } catch (Exception ignored) {}

        // Try direct file system path (useful in dev)
        File f = new File("src/main/resources/static/images/deloitte_logo.png");
        if (f.exists()) {
            try { return new FileInputStream(f); } catch (Exception ignored) {}
        }
        return null;
    }

    // ══════════════════════════════════════════════════════════════════════════
    //  SECTION HEADING (Heading1 style equivalent)
    // ══════════════════════════════════════════════════════════════════════════

    /**
     * Renders a section heading that matches Heading1 in the Deloitte template:
     *   - Verdana 9pt bold #638E1B
     *   - Thin green underline/border below the paragraph
     *
     * The sample template uses the Heading1 paragraph style which is defined as
     * Verdana 9pt bold #638E1B with an outline level of 0.
     */
    private void addHeading1(XWPFDocument doc, String text) {
        XWPFParagraph p = doc.createParagraph();
        setParaSpacing(p, 200, 60);

        // Green bottom border – thin rule that appears under each heading
        CTPPr pPr = getOrCreatePPr(p);
        CTPBdr pBdr = pPr.isSetPBdr() ? pPr.getPBdr() : pPr.addNewPBdr();
        CTBorder bot = pBdr.isSetBottom() ? pBdr.getBottom() : pBdr.addNewBottom();
        bot.setVal(STBorder.SINGLE);
        bot.setSz(BigInteger.valueOf(4));   // 0.5pt
        bot.setColor(GREEN);
        bot.setSpace(BigInteger.valueOf(4));

        XWPFRun run = p.createRun();
        run.setText(text);
        run.setFontFamily(FONT);
        run.setFontSize(9);
        run.setBold(true);
        run.setColor(GREEN);
    }

    // ══════════════════════════════════════════════════════════════════════════
    //  BODY HELPERS
    // ══════════════════════════════════════════════════════════════════════════

    /** Green bold tagline "Your potential, unleashed." */
    private void addTagline(XWPFDocument doc) {
        XWPFParagraph p = doc.createParagraph();
        setParaSpacing(p, 160, 80);
        XWPFRun run = p.createRun();
        run.setText("Your potential, unleashed.");
        run.setFontFamily(FONT);
        run.setFontSize(9);
        run.setBold(true);
        run.setColor(GREEN);
    }

    /** Standard body paragraph – Verdana 9pt black. */
    private void addBody(XWPFDocument doc, String text) {
        XWPFParagraph p = doc.createParagraph();
        setParaSpacing(p, 60, 60);
        XWPFRun run = p.createRun();
        run.setText(text);
        run.setFontFamily(FONT);
        run.setFontSize(9);
        run.setColor(BLACK);
    }

    /** Bold label paragraph (e.g. "Key Responsibilities:"). */
    private void addBoldLabel(XWPFDocument doc, String text) {
        XWPFParagraph p = doc.createParagraph();
        setParaSpacing(p, 120, 60);
        XWPFRun run = p.createRun();
        run.setText(text);
        run.setFontFamily(FONT);
        run.setFontSize(9);
        run.setBold(true);
        run.setColor(BLACK);
    }

    /**
     * "As a <bold role> in our <bold team> you'll build and nurture..."
     * Matches the mixed bold/normal run pattern in the sample.
     */
    private void addWorkProfileIntro(XWPFDocument doc, JdData data) {
        String role = isNotBlank(data.getRoleTitle()) ? data.getRoleTitle() : "professional";
        String team = isNotBlank(data.getSubServiceArea()) ? data.getSubServiceArea()
                : isNotBlank(data.getServiceArea()) ? data.getServiceArea() : "our team";

        XWPFParagraph p = doc.createParagraph();
        setParaSpacing(p, 60, 60);

        appendRun(p, "As an ", FONT, 9, false, BLACK);
        appendRun(p, role,      FONT, 9, true,  BLACK);
        appendRun(p, " in our ", FONT, 9, false, BLACK);
        appendRun(p, team,      FONT, 9, true,  BLACK);
        appendRun(p,
                " you\u2019ll build and nurture positive working relationships with teams and "
                        + "clients with the intention to exceed client expectations.",
                FONT, 9, false, BLACK);
    }

    /** Bullet point via real OOXML numbering (numId=1). */
    private void addBullet(XWPFDocument doc, String text) {
        XWPFParagraph p = doc.createParagraph();
        setParaSpacing(p, 40, 40);

        CTPPr pPr = getOrCreatePPr(p);

        // Numbering reference
        CTNumPr numPr = pPr.isSetNumPr() ? pPr.getNumPr() : pPr.addNewNumPr();
        numPr.addNewIlvl().setVal(BigInteger.ZERO);
        numPr.addNewNumId().setVal(BigInteger.valueOf(BULLET_NUM_ID));

        // Indentation
        CTInd ind = pPr.isSetInd() ? pPr.getInd() : pPr.addNewInd();
        ind.setLeft(BigInteger.valueOf(720));
        ind.setHanging(BigInteger.valueOf(360));

        XWPFRun run = p.createRun();
        run.setText(text);
        run.setFontFamily(FONT);
        run.setFontSize(9);
        run.setColor(BLACK);
    }

    /** Adds a list of bullet points; handles null/empty gracefully. */
    private void addBullets(XWPFDocument doc, List<String> items) {
        if (items == null || items.isEmpty()) return;
        for (String item : items) {
            if (isNotBlank(item)) addBullet(doc, item);
        }
    }

    /** Empty spacer paragraph. */
    private void addSpacer(XWPFDocument doc) {
        XWPFParagraph p = doc.createParagraph();
        setParaSpacing(p, 40, 40);
        p.createRun().setText("");
    }

    /** Thin horizontal rule + copyright text at the bottom of the document. */
    private void addFooter(XWPFDocument doc) {
        addSpacer(doc);

        // Rule paragraph
        XWPFParagraph rule = doc.createParagraph();
        setParaSpacing(rule, 200, 80);

        CTPPr pPr = getOrCreatePPr(rule);
        CTPBdr pBdr = pPr.isSetPBdr() ? pPr.getPBdr() : pPr.addNewPBdr();
        CTBorder bot = pBdr.isSetBottom() ? pBdr.getBottom() : pBdr.addNewBottom();
        bot.setVal(STBorder.SINGLE);
        bot.setSz(BigInteger.valueOf(6));
        bot.setColor(GREEN_RULE);
        bot.setSpace(BigInteger.valueOf(4));
        rule.createRun().setText("");

        // Copyright text
        XWPFParagraph copy = doc.createParagraph();
        setParaSpacing(copy, 60, 60);
        XWPFRun run = copy.createRun();
        run.setText("\u00A9 Deloitte Touche Tohmatsu India LLP. All rights reserved.");
        run.setFontFamily(FONT);
        run.setFontSize(7);
        run.setColor("999999");
    }

    // ══════════════════════════════════════════════════════════════════════════
    //  DATA HELPERS
    // ══════════════════════════════════════════════════════════════════════════

    private String buildBreadcrumb(JdData d) {
        StringBuilder sb = new StringBuilder();
        appendPart(sb, d.getFunction());
        appendPart(sb, d.getServiceArea());
        appendPart(sb, d.getSubServiceArea());
        appendPart(sb, d.getRoleTitle());
        appendPart(sb, d.getJobLevel());
        return sb.length() == 0 ? "Deloitte" : sb.toString();
    }

    private void appendPart(StringBuilder sb, String val) {
        if (isNotBlank(val)) {
            if (sb.length() > 0) sb.append(" | ");
            sb.append(val.trim());
        }
    }

    private String buildTeamDescription(JdData data) {
        if (isNotBlank(data.getTeamDescription())) return data.getTeamDescription();
        String area = isNotBlank(data.getServiceArea()) ? data.getServiceArea() : "Risk Advisory";
        return area + " Team is about much more than just the numbers. It\u2019s about attesting "
                + "to accomplishments and challenges and helping to assure strong foundations for "
                + "future aspirations. Deloitte exemplifies what, how, and why of change so you\u2019re "
                + "always ready to act ahead.";
    }

    // ══════════════════════════════════════════════════════════════════════════
    //  LOW-LEVEL HELPERS
    // ══════════════════════════════════════════════════════════════════════════

    private void setParaSpacing(XWPFParagraph p, int before, int after) {
        CTPPr pPr = getOrCreatePPr(p);
        CTSpacing sp = pPr.isSetSpacing() ? pPr.getSpacing() : pPr.addNewSpacing();
        sp.setBefore(BigInteger.valueOf(before));
        sp.setAfter(BigInteger.valueOf(after));
    }

    private CTPPr getOrCreatePPr(XWPFParagraph p) {
        CTPPr pPr = p.getCTP().getPPr();
        if (pPr == null) pPr = p.getCTP().addNewPPr();
        return pPr;
    }

    private XWPFRun appendRun(XWPFParagraph p, String text,
                              String font, int size, boolean bold, String colour) {
        XWPFRun run = p.createRun();
        run.setText(text);
        run.setFontFamily(font);
        run.setFontSize(size);
        run.setBold(bold);
        run.setColor(colour);
        return run;
    }

    private boolean isNotBlank(String s) {
        return s != null && !s.isBlank();
    }
}