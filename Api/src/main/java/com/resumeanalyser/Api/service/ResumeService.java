// --- File: src/main/java/com/resumeanalyser/Api/service/ResumeAnalysisService.java ---
package com.resumeanalyser.Api.service;

import com.resumeanalyser.Api.model.ResumeModel;
import org.apache.pdfbox.pdmodel.PDDocument; // <-- Import from PDFBox
import org.apache.pdfbox.text.PDFTextStripper; // <-- Import from PDFBox
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Service
public class ResumeService{

    private static final int MAX_SCORE = 100;

    /**
     * Analyzes the content of a resume file.
     * @param file The resume file, expected to be a PDF.
     * @return A ResumeModel with the analysis.
     * @throws IOException If the file cannot be read or is not a valid PDF.
     */
    public ResumeModel analyze(MultipartFile file) throws IOException {
        String text;

        // --- Start of Changed Block ---
        // 1. Extract text from the PDF file using Apache PDFBox
        // We use a try-with-resources block to ensure the document is closed automatically.
        try (InputStream inputStream = file.getInputStream();
             PDDocument document = PDDocument.load(inputStream)) {

            if (document.isEncrypted()) {
                // Cannot process encrypted PDFs
                throw new IOException("Cannot process an encrypted PDF document.");
            }

            PDFTextStripper stripper = new PDFTextStripper();
            text = stripper.getText(document);
        } catch (Exception e) {
            // This will catch errors if the file is not a PDF or is corrupted.
            throw new IOException("Failed to parse the PDF file. Please ensure it is a valid, unencrypted PDF.", e);
        }
        // --- End of Changed Block ---

        String lowerCaseText = text.toLowerCase();

        ResumeModel model = new ResumeModel();
        Map<String, Boolean> checklist = new HashMap<>();
        List<String> recommendations = new ArrayList<>();
        Map<String, String> extractedData = new HashMap<>();

        // 2. Perform Analysis and Scoring (This part remains the same)
        checkContactInfo(lowerCaseText, checklist, recommendations, extractedData);
        checkSections(lowerCaseText, checklist, recommendations);
        checkActionVerbs(lowerCaseText, checklist, recommendations);
        checkQuantifiableData(text, checklist, recommendations);
        checkLength(text, checklist, recommendations);

        // 3. Calculate ATS Score (This part remains the same)
        long passedChecks = checklist.values().stream().filter(Boolean::booleanValue).count();
        int score = (int) (((double) passedChecks / checklist.size()) * MAX_SCORE);

        model.setAtsScore(score);
        model.setChecklist(checklist);
        model.setRecommendations(recommendations);
        model.setExtractedData(extractedData);

        return model;
    }

    private void checkContactInfo(String text, Map<String, Boolean> checklist, List<String> recommendations, Map<String, String> extractedData) {
        // Email check
        Pattern emailPattern = Pattern.compile("[a-zA-Z0-9._%+-]+@[a-zA-Z0-9.-]+\\.[a-zA-Z]{2,6}");
        Matcher emailMatcher = emailPattern.matcher(text);
        if (emailMatcher.find()) {
            checklist.put("Email Address Present", true);
            extractedData.put("Email", emailMatcher.group());
        } else {
            checklist.put("Email Address Present", false);
            recommendations.add("Add your email address so recruiters can contact you.");
        }

        // Phone number check (simple North American format)
        Pattern phonePattern = Pattern.compile("(\\d{3}[- .]?){2}\\d{4}");
        Matcher phoneMatcher = phonePattern.matcher(text);
        if (phoneMatcher.find()) {
            checklist.put("Phone Number Present", true);
            extractedData.put("Phone", phoneMatcher.group());
        } else {
            checklist.put("Phone Number Present", false);
            recommendations.add("Include a phone number for easy contact.");
        }
    }

    private void checkSections(String text, Map<String, Boolean> checklist, List<String> recommendations) {
        if (text.contains("experience") || text.contains("employment history")) {
            checklist.put("Experience Section", true);
        } else {
            checklist.put("Experience Section", false);
            recommendations.add("Add an 'Experience' section to detail your work history.");
        }

        if (text.contains("education")) {
            checklist.put("Education Section", true);
        } else {
            checklist.put("Education Section", false);
            recommendations.add("Include an 'Education' section with your degrees and qualifications.");
        }

        if (text.contains("skills")) {
            checklist.put("Skills Section", true);
        } else {
            checklist.put("Skills Section", false);
            recommendations.add("A dedicated 'Skills' section helps highlight your abilities.");
        }
    }

    private void checkActionVerbs(String text, Map<String, Boolean> checklist, List<String> recommendations) {
        // A small sample of action verbs
        String[] actionVerbs = {"managed", "developed", "led", "created", "implemented", "increased", "reduced"};
        boolean found = false;
        for (String verb : actionVerbs) {
            if (text.contains(verb)) {
                found = true;
                break;
            }
        }
        if (found) {
            checklist.put("Uses Action Verbs", true);
        } else {
            checklist.put("Uses Action Verbs", false);
            recommendations.add("Start bullet points with strong action verbs (e.g., 'Managed', 'Developed', 'Created') to describe your accomplishments.");
        }
    }

    private void checkQuantifiableData(String text, Map<String, Boolean> checklist, List<String> recommendations) {
        // Check for numbers or percentage signs
        Pattern numberPattern = Pattern.compile("(\\d|%)");
        if (numberPattern.matcher(text).find()) {
            checklist.put("Quantifiable Achievements", true);
        } else {
            checklist.put("Quantifiable Achievements", false);
            recommendations.add("Include numbers and metrics to quantify your achievements (e.g., 'Increased sales by 20%', 'Managed a team of 5').");
        }
    }

    private void checkLength(String text, Map<String, Boolean> checklist, List<String> recommendations) {
        // A rough estimate of pages. 500 words ~ 1 page.
        int wordCount = text.split("\\s+").length;
        if (wordCount > 1000) { // More than ~2 pages
            checklist.put("Resume Length (1-2 pages)", false);
            recommendations.add("Your resume seems a bit long. Aim for 1-2 pages for most roles.");
        } else if (wordCount < 200) { // Less than half a page
            checklist.put("Resume Length (1-2 pages)", false);
            recommendations.add("Your resume seems a bit short. Ensure you've included all relevant experience and skills.");
        } else {
            checklist.put("Resume Length (1-2 pages)", true);
        }
    }
}
