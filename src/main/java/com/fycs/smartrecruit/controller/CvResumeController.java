package com.fycs.smartrecruit.controller;

import cn.hutool.core.util.StrUtil;
import cn.hutool.json.JSONArray;
import cn.hutool.json.JSONObject;
import cn.hutool.json.JSONUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.fycs.smartrecruit.common.PageRequestUtil;
import com.fycs.smartrecruit.common.PermissionGuard;
import com.fycs.smartrecruit.common.ResultDTO;
import com.fycs.smartrecruit.dto.MatchScoreReqDTO;
import com.fycs.smartrecruit.entity.CvResume;
import com.fycs.smartrecruit.entity.JobPost;
import com.fycs.smartrecruit.mapper.CvResumeMapper;
import com.fycs.smartrecruit.mapper.JobPostMapper;
import com.fycs.smartrecruit.mapper.SysUserMapper;
import com.fycs.smartrecruit.service.ResumeMatchService;
import com.fycs.smartrecruit.service.ResumePoolService;
import com.fycs.smartrecruit.utils.AIResumeUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.Locale;
import java.util.Set;

@RestController
@RequestMapping("/sys/resume")
public class CvResumeController {

    private static final Set<String> SUPPORTED_EXTENSIONS = Set.of("pdf", "jpg", "jpeg", "png");

    @Value("${ai.deepseek.api-key}")
    private String deepSeekApiKey;

    @Value("${ai.deepseek.api-url}")
    private String deepSeekApiUrl;

    @Value("${resume.ocr.tessdata-path:}")
    private String tessdataPath;

    @Value("${resume.ocr.language:chi_sim+eng}")
    private String ocrLanguage;

    @Value("${resume.ocr.psm:11}")
    private int ocrPsm;

    @Value("${resume.ocr.scale-factor:1.8}")
    private double ocrScaleFactor;

    @Autowired
    private CvResumeMapper cvResumeMapper;

    @Autowired
    private JobPostMapper jobPostMapper;

    @Autowired
    private ResumeMatchService resumeMatchService;

    @Autowired
    private ResumePoolService resumePoolService;

    @Autowired
    private SysUserMapper sysUserMapper;

    @PostMapping("/uploadAndParse")
    public ResultDTO<CvResume> uploadAndParse(@RequestParam("file") MultipartFile file,
                                              @RequestAttribute("currentUserId") Long currentUserId) {
        if (file.isEmpty()) {
            return ResultDTO.error("Uploaded resume file cannot be empty.");
        }

        String originalFilename = file.getOriginalFilename();
        if (StrUtil.isBlank(originalFilename)) {
            return ResultDTO.error("Filename is invalid.");
        }

        String extension = getFileExtension(originalFilename);
        if (!SUPPORTED_EXTENSIONS.contains(extension)) {
            return ResultDTO.error("Unsupported file type. Only PDF/JPG/JPEG/PNG are allowed.");
        }

        String extractedText = AIResumeUtil.extractResumeText(file, tessdataPath, ocrLanguage, ocrPsm, ocrScaleFactor);
        String compactText = extractedText.replaceAll("\\s+", "");
        if (compactText.length() < 10) {
            return ResultDTO.error("No valid resume text extracted from the file.");
        }

        String aiParsedJsonStr = AIResumeUtil.callDeepSeekToParse(extractedText, deepSeekApiKey, deepSeekApiUrl);

        JSONObject parsedObj = JSONUtil.parseObj(aiParsedJsonStr);
        String coreSkills = resolveCoreSkills(parsedObj);

        CvResume resume = new CvResume();
        resume.setUserId(currentUserId);
        resume.setOriginalFileUrl("resume/" + originalFilename);
        resume.setAiParsedJson(aiParsedJsonStr);
        resume.setCoreSkills(coreSkills);

        cvResumeMapper.insert(resume);
        return ResultDTO.success(resume);
    }

    @PostMapping("/matchScore")
    public ResultDTO<JSONObject> matchScore(@RequestBody MatchScoreReqDTO req,
                                            @RequestAttribute("currentUserId") Long currentUserId) {
        if (req == null || req.getResumeId() == null || req.getJobPostId() == null) {
            return ResultDTO.error("resumeId and jobPostId are required.");
        }
        JSONObject response = resumeMatchService.matchScore(
                req.getResumeId(),
                req.getJobPostId(),
                currentUserId,
                deepSeekApiKey,
                deepSeekApiUrl
        );
        return ResultDTO.success(response);
    }

    @GetMapping("/matchHistory")
    public ResultDTO<JSONArray> matchHistory(@RequestParam("resumeId") Long resumeId,
                                             @RequestAttribute("currentUserId") Long currentUserId) {
        return ResultDTO.success(resumeMatchService.matchHistory(resumeId, currentUserId));
    }

    @GetMapping("/myList")
    public ResultDTO<List<CvResume>> myResumeList(@RequestAttribute("currentUserId") Long currentUserId) {
        LambdaQueryWrapper<CvResume> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(CvResume::getUserId, currentUserId)
                .orderByDesc(CvResume::getUpdateTime)
                .orderByDesc(CvResume::getId);
        return ResultDTO.success(cvResumeMapper.selectList(wrapper));
    }

    @GetMapping("/poolSearch")
    public ResultDTO<JSONObject> poolSearch(@RequestParam(value = "keyword", required = false) String keyword,
                                            @RequestParam(value = "skill", required = false) String skill,
                                            @RequestParam(value = "education", required = false) String education,
                                            @RequestParam(value = "recentCompany", required = false) String recentCompany,
                                            @RequestParam(value = "pageNo", defaultValue = "1") Integer pageNo,
                                            @RequestParam(value = "pageSize", defaultValue = "10") Integer pageSize,
                                            @RequestAttribute("currentUserId") Long currentUserId) {
        PermissionGuard.requireHrOrAdmin(currentUserId, sysUserMapper);
        PageRequestUtil.PageQuery page = PageRequestUtil.normalize(pageNo, pageSize);
        JSONObject data = resumePoolService.poolSearch(
                keyword,
                skill,
                education,
                recentCompany,
                page.pageNo(),
                page.pageSize(),
                page.offset()
        );
        return ResultDTO.success(data);
    }

    private String resolveCoreSkills(JSONObject parsedObj) {
        if (!parsedObj.containsKey("coreSkills")) {
            return "";
        }

        Object coreSkillsObj = parsedObj.get("coreSkills");
        if (coreSkillsObj instanceof JSONArray skillArray) {
            return skillArray.join(",");
        }
        return String.valueOf(coreSkillsObj);
    }

    private String getFileExtension(String filename) {
        if (!filename.contains(".")) {
            return "";
        }
        return filename.substring(filename.lastIndexOf('.') + 1).toLowerCase(Locale.ROOT);
    }
}
