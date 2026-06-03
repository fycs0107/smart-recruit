package com.fycs.smartrecruit.utils;

import cn.hutool.core.util.StrUtil;
import cn.hutool.http.HttpRequest;
import cn.hutool.http.HttpResponse;
import cn.hutool.json.JSONArray;
import cn.hutool.json.JSONObject;
import cn.hutool.json.JSONUtil;
import com.fycs.smartrecruit.common.ApiErrorCode;
import com.fycs.smartrecruit.common.BizException;
import net.sourceforge.tess4j.ITesseract;
import net.sourceforge.tess4j.Tesseract;
import net.sourceforge.tess4j.TesseractException;
import net.sourceforge.tess4j.util.LoadLibs;
import org.apache.pdfbox.Loader;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.rendering.PDFRenderer;
import org.apache.pdfbox.text.PDFTextStripper;
import org.springframework.web.multipart.MultipartFile;

import javax.imageio.ImageIO;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Set;

public class AIResumeUtil {

    private static final Set<String> IMAGE_EXTENSIONS = Set.of("jpg", "jpeg", "png");
    private static final int MIN_VALID_TEXT_LENGTH = 20;
    private static final String DEEPSEEK_MODEL = "deepseek-chat";
    private static final int DEEPSEEK_TIMEOUT_MS = 30000;
    private static final int DEEPSEEK_MAX_RETRIES = 3;
    private static final long DEEPSEEK_RETRY_BACKOFF_MS = 1500L;
    private static final String DEFAULT_MATCH_EVALUATION =
            "Insufficient data for confident match. Add more project evidence and retry.";
    private static final String DEFAULT_INTERVIEW_NEXT_STEP =
            "Schedule a follow-up interview to verify project depth and role fit.";
    private static final String[] DEFAULT_COPILOT_QUESTIONS = {
            "Describe the most complex project you led and why you chose its architecture.",
            "How did you troubleshoot and resolve a performance bottleneck in production?",
            "Which key skill did you improve most in the past year?",
            "How do you collaborate with product and QA to deliver quality?",
            "If hired, what are your first 3-month goals and milestones?"
    };
    private static final String[] DEFAULT_COPILOT_INTENTS = {
            "Validate project complexity ownership",
            "Validate troubleshooting and optimization ability",
            "Validate learning and growth potential",
            "Validate cross-team communication",
            "Validate onboarding and execution planning"
    };

    private AIResumeUtil() {
    }

    public static String extractResumeText(MultipartFile file, String tessdataPath, String language,
                                           int pageSegMode, double scaleFactor) {
        String extension = getFileExtension(file.getOriginalFilename());
        if ("pdf".equals(extension)) {
            return extractTextFromPdfWithOcrFallback(file, tessdataPath, language, pageSegMode, scaleFactor);
        }
        if (IMAGE_EXTENSIONS.contains(extension)) {
            return extractTextFromImage(file, tessdataPath, language, pageSegMode, scaleFactor);
        }
        throw badRequest("Unsupported file type. Only PDF/JPG/JPEG/PNG are allowed.");
    }

    public static String callDeepSeekToParse(String resumeText, String apiKey, String apiUrl) {
        String systemPrompt = "You are a professional HR resume parser. Extract fields and return JSON only."
                + " Required fields: name, phone, education, recentCompany, coreSkills."
                + " Use 'Not provided' when missing. coreSkills must be a string array."
                + " Do not output markdown or explanations.";
        String userPrompt = "Resume text:\n" + StrUtil.blankToDefault(resumeText, "");

        String aiContent = requestDeepSeekContent(systemPrompt, userPrompt, apiKey, apiUrl);
        return normalizeResumeParsedJson(aiContent);
    }

    public static String callDeepSeekToMatchScore(String resumeJson, String jobTitle, String jobDescription,
                                                   String requiredSkills, String apiKey, String apiUrl) {
        String systemPrompt = "You are a senior technical interviewer. Compare resume and job requirement strictly."
                + " Return JSON only with exactly two fields: score, evaluation."
                + " score must be an integer between 0 and 100."
                + " evaluation must be concise within 100 Chinese characters and include both strengths and gaps."
                + " Do not output markdown, explanations or extra fields.";

        String userPrompt = "Resume JSON:\n" + StrUtil.blankToDefault(resumeJson, "") + "\n\n"
                + "Job title:\n" + StrUtil.blankToDefault(jobTitle, "") + "\n\n"
                + "Job description:\n" + StrUtil.blankToDefault(jobDescription, "") + "\n\n"
                + "Required skills(comma separated):\n" + StrUtil.blankToDefault(requiredSkills, "");

        String aiContent = requestDeepSeekContent(systemPrompt, userPrompt, apiKey, apiUrl);
        return normalizeMatchScoreJson(aiContent);
    }

    public static String callDeepSeekToGenerateCopilot(String resumeJson, String jobTitle, String jobDescription,
                                                        String requiredSkills, String apiKey, String apiUrl) {
        String systemPrompt = "You are a senior interviewer copilot. Generate pre-interview assessment JSON only."
                + " Required JSON fields: radar, questions."
                + " radar must contain integer scores 0-100: skillMatch, experienceMatch, communicationRisk,"
                + " stabilityRisk, learningAbility."
                + " questions must be an array of 5 objects, each object contains question and intent."
                + " Do not output markdown, explanations, or extra top-level fields.";

        String userPrompt = "Resume JSON:\n" + StrUtil.blankToDefault(resumeJson, "") + "\n\n"
                + "Job title:\n" + StrUtil.blankToDefault(jobTitle, "") + "\n\n"
                + "Job description:\n" + StrUtil.blankToDefault(jobDescription, "") + "\n\n"
                + "Required skills(comma separated):\n" + StrUtil.blankToDefault(requiredSkills, "");

        String aiContent = requestDeepSeekContent(systemPrompt, userPrompt, apiKey, apiUrl);
        return normalizeCopilotJson(aiContent);
    }

    public static String callDeepSeekToGenerateInterviewSuggestion(String resumeJson, String jobTitle,
                                                                    int technicalScore, int communicationScore,
                                                                    int potentialScore, String riskNotes,
                                                                    String overallComment, String apiKey,
                                                                    String apiUrl) {
        String systemPrompt = "You are a senior hiring committee assistant. Return JSON only."
                + " Required fields: hiringSuggestion, strengths, risks, nextStep."
                + " hiringSuggestion must be one of: HIRE, HOLD, REJECT."
                + " strengths and risks must be arrays of short strings."
                + " nextStep must be a concise Chinese sentence within 60 characters."
                + " Do not output markdown or explanations.";

        String userPrompt = "Resume JSON:\n" + StrUtil.blankToDefault(resumeJson, "") + "\n\n"
                + "Job title:\n" + StrUtil.blankToDefault(jobTitle, "") + "\n\n"
                + "Interview scores:\n"
                + "technicalScore=" + technicalScore + "\n"
                + "communicationScore=" + communicationScore + "\n"
                + "potentialScore=" + potentialScore + "\n\n"
                + "Risk notes:\n" + StrUtil.blankToDefault(riskNotes, "") + "\n\n"
                + "Overall comment:\n" + StrUtil.blankToDefault(overallComment, "");

        String aiContent = requestDeepSeekContent(systemPrompt, userPrompt, apiKey, apiUrl);
        return normalizeInterviewSuggestionJson(aiContent);
    }

    private static String requestDeepSeekContent(String systemPrompt, String userPrompt, String apiKey, String apiUrl) {
        if (StrUtil.isBlank(apiKey)) {
            throw badRequest("DeepSeek api-key is blank.");
        }
        if (StrUtil.isBlank(apiUrl)) {
            throw badRequest("DeepSeek api-url is blank.");
        }

        RuntimeException lastError = null;
        for (int attempt = 1; attempt <= DEEPSEEK_MAX_RETRIES; attempt++) {
            try {
                return doRequestDeepSeekContent(systemPrompt, userPrompt, apiKey, apiUrl);
            } catch (RuntimeException e) {
                lastError = e;
                if (attempt < DEEPSEEK_MAX_RETRIES) {
                    sleepQuietly(DEEPSEEK_RETRY_BACKOFF_MS * attempt);
                }
            }
        }
        throw externalError("DeepSeek request failed after " + DEEPSEEK_MAX_RETRIES
                + " attempts. Last error: " + (lastError == null ? "unknown" : lastError.getMessage()));
    }

    private static String doRequestDeepSeekContent(String systemPrompt, String userPrompt, String apiKey, String apiUrl) {
        JSONArray messages = new JSONArray();
        messages.add(new JSONObject().set("role", "system").set("content", systemPrompt));
        messages.add(new JSONObject().set("role", "user").set("content", userPrompt));

        JSONObject requestBody = new JSONObject();
        requestBody.set("model", DEEPSEEK_MODEL);
        requestBody.set("messages", messages);

        HttpResponse response = HttpRequest.post(apiUrl)
                .header("Authorization", "Bearer " + apiKey)
                .header("Content-Type", "application/json")
                .body(requestBody.toString())
                .timeout(DEEPSEEK_TIMEOUT_MS)
                .execute();

        int status = response.getStatus();
        String responseStr = StrUtil.blankToDefault(response.body(), "");
        if (status < 200 || status >= 300) {
            throw externalError("DeepSeek request failed, http status=" + status
                    + ", body=" + truncateForLog(responseStr, 300));
        }

        JSONObject responseJson;
        try {
            responseJson = JSONUtil.parseObj(responseStr);
        } catch (Exception e) {
            throw externalError("Failed to parse DeepSeek response: " + e.getMessage());
        }
        if (responseJson.containsKey("error")) {
            JSONObject errorObj = responseJson.getJSONObject("error");
            String errorMsg = errorObj == null ? "unknown error" : errorObj.getStr("message");
            throw externalError("DeepSeek request failed: " + StrUtil.blankToDefault(errorMsg, "unknown error"));
        }

        JSONArray choices = responseJson.getJSONArray("choices");
        if (choices == null || choices.isEmpty()) {
            throw externalError("DeepSeek response missing choices.");
        }
        JSONObject firstChoice = choices.getJSONObject(0);
        if (firstChoice == null) {
            throw externalError("DeepSeek response has empty first choice.");
        }
        JSONObject messageObj = firstChoice.getJSONObject("message");
        if (messageObj == null) {
            throw externalError("DeepSeek response missing message.");
        }
        String aiContent = messageObj.getStr("content");
        if (StrUtil.isBlank(aiContent)) {
            throw externalError("DeepSeek response content is blank.");
        }
        return sanitizeAiJson(aiContent);
    }

    private static String normalizeResumeParsedJson(String aiContent) {
        JSONObject parsed = parseJsonObjectOrNull(aiContent);
        JSONObject normalized = new JSONObject();
        normalized.set("name", readString(parsed, "name", "Not provided"));
        normalized.set("phone", readString(parsed, "phone", "Not provided"));
        normalized.set("education", readString(parsed, "education", "Not provided"));
        normalized.set("recentCompany", readString(parsed, "recentCompany", "Not provided"));
        normalized.set("coreSkills", normalizeCoreSkills(parsed == null ? null : parsed.get("coreSkills")));
        return normalized.toString();
    }

    private static String normalizeMatchScoreJson(String aiContent) {
        JSONObject parsed = parseJsonObjectOrNull(aiContent);
        JSONObject normalized = new JSONObject();

        int score = normalizeScore(parsed == null ? null : parsed.get("score"), 0);
        String evaluation = readString(parsed, "evaluation", DEFAULT_MATCH_EVALUATION);
        normalized.set("score", score);
        normalized.set("evaluation", truncate(evaluation, 100));
        return normalized.toString();
    }

    private static String normalizeCopilotJson(String aiContent) {
        JSONObject parsed = parseJsonObjectOrNull(aiContent);
        JSONObject normalized = new JSONObject();
        JSONObject radar = new JSONObject();

        JSONObject sourceRadar = parsed == null ? null : parsed.getJSONObject("radar");
        radar.set("skillMatch", normalizeScore(sourceRadar == null ? null : sourceRadar.get("skillMatch"), 50));
        radar.set("experienceMatch", normalizeScore(sourceRadar == null ? null : sourceRadar.get("experienceMatch"), 50));
        radar.set("communicationRisk", normalizeScore(sourceRadar == null ? null : sourceRadar.get("communicationRisk"), 50));
        radar.set("stabilityRisk", normalizeScore(sourceRadar == null ? null : sourceRadar.get("stabilityRisk"), 50));
        radar.set("learningAbility", normalizeScore(sourceRadar == null ? null : sourceRadar.get("learningAbility"), 50));

        JSONArray questions = normalizeQuestions(parsed == null ? null : parsed.getJSONArray("questions"));
        normalized.set("radar", radar);
        normalized.set("questions", questions);
        return normalized.toString();
    }

    private static String normalizeInterviewSuggestionJson(String aiContent) {
        JSONObject parsed = parseJsonObjectOrNull(aiContent);
        JSONObject normalized = new JSONObject();

        String hiringSuggestion = readString(parsed, "hiringSuggestion", "HOLD").toUpperCase(Locale.ROOT);
        if (!"HIRE".equals(hiringSuggestion) && !"HOLD".equals(hiringSuggestion) && !"REJECT".equals(hiringSuggestion)) {
            hiringSuggestion = "HOLD";
        }
        normalized.set("hiringSuggestion", hiringSuggestion);
        normalized.set("strengths", normalizeTextArray(parsed == null ? null : parsed.get("strengths"),
                "No clear strengths extracted."));
        normalized.set("risks", normalizeTextArray(parsed == null ? null : parsed.get("risks"),
                "No explicit risks extracted."));
        normalized.set("nextStep", truncate(readString(parsed, "nextStep", DEFAULT_INTERVIEW_NEXT_STEP), 60));
        return normalized.toString();
    }

    private static JSONArray normalizeCoreSkills(Object value) {
        JSONArray result = new JSONArray();
        if (value instanceof JSONArray array) {
            for (Object item : array) {
                String skill = StrUtil.trim(item == null ? "" : String.valueOf(item));
                if (StrUtil.isNotBlank(skill)) {
                    result.add(skill);
                }
            }
        } else if (value != null) {
            String raw = StrUtil.trim(String.valueOf(value));
            if (StrUtil.isNotBlank(raw)) {
                String[] split = raw.split("[,;，；/、\\s]+");
                for (String item : split) {
                    String skill = StrUtil.trim(item);
                    if (StrUtil.isNotBlank(skill)) {
                        result.add(skill);
                    }
                }
            }
        }
        if (result.isEmpty()) {
            result.add("Not provided");
        }
        return result;
    }

    private static JSONArray normalizeQuestions(JSONArray source) {
        List<JSONObject> normalizedQuestions = new ArrayList<>();
        if (source != null) {
            for (Object item : source) {
                if (!(item instanceof JSONObject questionObj)) {
                    continue;
                }
                String question = readQuestion(questionObj);
                if (StrUtil.isBlank(question)) {
                    continue;
                }
                String intent = readIntent(questionObj);
                JSONObject normalized = new JSONObject();
                normalized.set("question", truncate(question, 180));
                normalized.set("intent", truncate(intent, 120));
                normalizedQuestions.add(normalized);
                if (normalizedQuestions.size() >= 5) {
                    break;
                }
            }
        }

        for (int i = normalizedQuestions.size(); i < 5; i++) {
            JSONObject fallback = new JSONObject();
            fallback.set("question", DEFAULT_COPILOT_QUESTIONS[i]);
            fallback.set("intent", DEFAULT_COPILOT_INTENTS[i]);
            normalizedQuestions.add(fallback);
        }

        JSONArray result = new JSONArray();
        for (JSONObject question : normalizedQuestions) {
            result.add(question);
        }
        return result;
    }

    private static JSONArray normalizeTextArray(Object value, String defaultText) {
        JSONArray result = new JSONArray();
        if (value instanceof JSONArray array) {
            for (Object item : array) {
                String text = StrUtil.trim(item == null ? "" : String.valueOf(item));
                if (StrUtil.isNotBlank(text)) {
                    result.add(truncate(text, 60));
                }
                if (result.size() >= 5) {
                    break;
                }
            }
        } else if (value != null) {
            String text = StrUtil.trim(String.valueOf(value));
            if (StrUtil.isNotBlank(text)) {
                result.add(truncate(text, 60));
            }
        }
        if (result.isEmpty()) {
            result.add(defaultText);
        }
        return result;
    }

    private static String readQuestion(JSONObject questionObj) {
        String question = StrUtil.trim(questionObj.getStr("question"));
        if (StrUtil.isBlank(question)) {
            question = StrUtil.trim(questionObj.getStr("title"));
        }
        return question;
    }

    private static String readIntent(JSONObject questionObj) {
        String intent = StrUtil.trim(questionObj.getStr("intent"));
        if (StrUtil.isBlank(intent)) {
            intent = StrUtil.trim(questionObj.getStr("purpose"));
        }
        if (StrUtil.isBlank(intent)) {
            intent = "Validate role fit and evidence quality";
        }
        return intent;
    }

    private static JSONObject parseJsonObjectOrNull(String input) {
        String sanitized = sanitizeAiJson(input);
        if (StrUtil.isBlank(sanitized)) {
            return null;
        }
        try {
            return JSONUtil.parseObj(sanitized);
        } catch (Exception e) {
            return null;
        }
    }

    private static String readString(JSONObject data, String key, String defaultValue) {
        if (data == null || StrUtil.isBlank(key)) {
            return defaultValue;
        }
        String value = StrUtil.trim(data.getStr(key));
        return StrUtil.isBlank(value) ? defaultValue : value;
    }

    private static int normalizeScore(Object value, int defaultValue) {
        int score = defaultValue;
        if (value instanceof Number number) {
            score = number.intValue();
        } else if (value != null) {
            String raw = StrUtil.trim(String.valueOf(value));
            if (StrUtil.isNotBlank(raw)) {
                try {
                    score = (int) Math.round(Double.parseDouble(raw));
                } catch (Exception ignore) {
                    score = defaultValue;
                }
            }
        }
        if (score < 0) {
            return 0;
        }
        if (score > 100) {
            return 100;
        }
        return score;
    }

    private static String truncate(String text, int maxLength) {
        if (StrUtil.isBlank(text) || maxLength <= 0) {
            return "";
        }
        return text.length() <= maxLength ? text : text.substring(0, maxLength);
    }

    private static String truncateForLog(String text, int maxLength) {
        if (StrUtil.isBlank(text)) {
            return "";
        }
        String compact = text.replaceAll("\\s+", " ");
        return compact.length() <= maxLength ? compact : compact.substring(0, maxLength);
    }

    private static void sleepQuietly(long millis) {
        if (millis <= 0) {
            return;
        }
        try {
            Thread.sleep(millis);
        } catch (InterruptedException ignored) {
            Thread.currentThread().interrupt();
        }
    }

    private static String extractTextFromPdfWithOcrFallback(MultipartFile file, String tessdataPath, String language,
                                                             int pageSegMode, double scaleFactor) {
        String directText = extractTextFromPdf(file);
        if (isTextEnough(directText)) {
            return directText;
        }
        return extractTextFromPdfByOcr(file, tessdataPath, language, pageSegMode, scaleFactor);
    }

    public static String extractTextFromPdf(MultipartFile file) {
        try (PDDocument document = Loader.loadPDF(file.getBytes())) {
            PDFTextStripper stripper = new PDFTextStripper();
            return StrUtil.blankToDefault(stripper.getText(document), "");
        } catch (Exception e) {
            throw badRequest("Failed to parse PDF text: " + e.getMessage());
        }
    }

    private static String extractTextFromPdfByOcr(MultipartFile file, String tessdataPath, String language,
                                                   int pageSegMode, double scaleFactor) {
        try (PDDocument document = Loader.loadPDF(file.getBytes())) {
            PDFRenderer renderer = new PDFRenderer(document);
            ITesseract tesseract = buildTesseract(tessdataPath, language, pageSegMode);

            StringBuilder textBuilder = new StringBuilder();
            for (int pageIndex = 0; pageIndex < document.getNumberOfPages(); pageIndex++) {
                BufferedImage pageImage = renderer.renderImageWithDPI(pageIndex, 300);
                BufferedImage processedImage = preprocessImage(pageImage, scaleFactor);
                textBuilder.append(tesseract.doOCR(processedImage)).append('\n');
            }
            return textBuilder.toString();
        } catch (TesseractException e) {
            throw buildOcrException(e, language, tessdataPath);
        } catch (Exception e) {
            throw badRequest("Failed to OCR PDF: " + e.getMessage());
        }
    }

    private static String extractTextFromImage(MultipartFile file, String tessdataPath, String language,
                                               int pageSegMode, double scaleFactor) {
        try {
            BufferedImage image = ImageIO.read(file.getInputStream());
            if (image == null) {
                throw badRequest("Cannot decode uploaded image.");
            }

            ITesseract tesseract = buildTesseract(tessdataPath, language, pageSegMode);
            BufferedImage processedImage = preprocessImage(image, scaleFactor);
            return tesseract.doOCR(processedImage);
        } catch (TesseractException e) {
            throw buildOcrException(e, language, tessdataPath);
        } catch (IOException e) {
            throw badRequest("Failed to read uploaded image: " + e.getMessage());
        }
    }

    private static ITesseract buildTesseract(String tessdataPath, String language, int pageSegMode) {
        Tesseract tesseract = new Tesseract();

        String resolvedLanguage = StrUtil.blankToDefault(language, "chi_sim+eng");
        int resolvedPsm = normalizePageSegMode(pageSegMode);
        tesseract.setLanguage(resolvedLanguage);
        tesseract.setPageSegMode(resolvedPsm);
        tesseract.setOcrEngineMode(1);

        if (StrUtil.isNotBlank(tessdataPath)) {
            tesseract.setDatapath(tessdataPath);
            return tesseract;
        }

        File extractedTessData = LoadLibs.extractTessResources("tessdata");
        tesseract.setDatapath(extractedTessData.getAbsolutePath());
        return tesseract;
    }

    private static BufferedImage preprocessImage(BufferedImage source, double scaleFactor) {
        double safeScale = normalizeScaleFactor(scaleFactor);
        int targetWidth = Math.max(1, (int) Math.round(source.getWidth() * safeScale));
        int targetHeight = Math.max(1, (int) Math.round(source.getHeight() * safeScale));

        BufferedImage scaled = new BufferedImage(targetWidth, targetHeight, BufferedImage.TYPE_INT_RGB);
        Graphics2D scaledGraphics = scaled.createGraphics();
        try {
            scaledGraphics.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BICUBIC);
            scaledGraphics.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
            scaledGraphics.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            scaledGraphics.drawImage(source, 0, 0, targetWidth, targetHeight, null);
        } finally {
            scaledGraphics.dispose();
        }

        BufferedImage gray = new BufferedImage(targetWidth, targetHeight, BufferedImage.TYPE_BYTE_GRAY);
        Graphics2D grayGraphics = gray.createGraphics();
        try {
            grayGraphics.drawImage(scaled, 0, 0, null);
        } finally {
            grayGraphics.dispose();
        }
        return gray;
    }

    private static double normalizeScaleFactor(double scaleFactor) {
        if (scaleFactor < 1.5d) {
            return 1.5d;
        }
        if (scaleFactor > 2.0d) {
            return 2.0d;
        }
        return scaleFactor;
    }

    private static int normalizePageSegMode(int pageSegMode) {
        if (pageSegMode == 4 || pageSegMode == 11) {
            return pageSegMode;
        }
        return 11;
    }

    private static boolean isTextEnough(String text) {
        if (StrUtil.isBlank(text)) {
            return false;
        }
        String compact = text.replaceAll("\\s+", "");
        return compact.length() >= MIN_VALID_TEXT_LENGTH;
    }

    private static String sanitizeAiJson(String aiContent) {
        String trimmed = StrUtil.trim(aiContent);
        if (trimmed.startsWith("```")) {
            trimmed = trimmed.replaceFirst("^```(?:json)?\\s*", "");
            trimmed = trimmed.replaceFirst("\\s*```$", "");
        }
        return trimmed;
    }

    private static String getFileExtension(String filename) {
        if (StrUtil.isBlank(filename) || !filename.contains(".")) {
            return "";
        }
        return filename.substring(filename.lastIndexOf('.') + 1).toLowerCase(Locale.ROOT);
    }

    private static BizException buildOcrException(TesseractException e, String language, String tessdataPath) {
        String resolvedLanguage = StrUtil.blankToDefault(language, "chi_sim+eng");
        String resolvedPath = StrUtil.blankToDefault(tessdataPath, "auto-extracted tessdata");
        String msg = "OCR failed. Please ensure traineddata exists for language [" + resolvedLanguage + "] in path ["
                + resolvedPath + "]. Root cause: " + e.getMessage();
        return internalError(msg);
    }

    private static BizException badRequest(String message) {
        return new BizException(ApiErrorCode.BAD_REQUEST, message);
    }

    private static BizException externalError(String message) {
        return new BizException(ApiErrorCode.EXTERNAL_DEPENDENCY_ERROR, message);
    }

    private static BizException internalError(String message) {
        return new BizException(ApiErrorCode.INTERNAL_ERROR, message);
    }
}
