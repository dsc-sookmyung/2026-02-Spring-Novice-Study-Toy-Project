package team.gdgocspring.controller;

import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import team.gdgocspring.domain.Study;
import team.gdgocspring.repository.StudyRepository;
import team.gdgocspring.service.StudyUpdateService;
import team.gdgocspring.service.StudyRecruitmentService;

@Controller
@RequestMapping("/studies")
public class StudyUpdateController {

    private final StudyUpdateService studyService;
    private final StudyRepository studyRepository;
    private final StudyRecruitmentService recruitmentService;

    public StudyUpdateController(
            StudyUpdateService studyService,
            StudyRepository studyRepository,
            StudyRecruitmentService recruitmentService) {

        this.studyService = studyService;
        this.studyRepository = studyRepository;
        this.recruitmentService = recruitmentService;
    }

    // 스터디 수정 화면 표시
    @GetMapping("/{id}/edit")
    public String editStudy(
            @PathVariable Long id,
            Model model,
            @AuthenticationPrincipal OAuth2User principal) {

        if (principal == null) {
            return "redirect:/login";
        }

        Study study = studyRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException(
                        "존재하지 않는 스터디입니다."));

        String googleSubject = principal.getAttribute("sub");

        if (!study.getLeader().getGoogleSubject().equals(googleSubject)) {
            throw new IllegalArgumentException(
                    "스터디장만 수정할 수 있습니다.");
        }

        model.addAttribute("study", study);
        model.addAttribute("editing", true);
        model.addAttribute("currentParticipants",
                recruitmentService.getCurrentParticipants(id));

        return "studyForm";
    }

    // 스터디 수정 요청 처리
    @PostMapping("/{id}/edit")
    public String updateStudy(
            @PathVariable Long id,
            @RequestParam String title,
            @RequestParam String content,
            @RequestParam Integer capacity,
            @RequestParam String recruitmentStatus,
            @AuthenticationPrincipal OAuth2User principal,
            RedirectAttributes redirectAttributes) {

        if (principal == null) {
            return "redirect:/login";
        }

        String googleSubject = principal.getAttribute("sub");

        try {
            studyService.updateStudy(
                    id, googleSubject, title, content,
                    capacity, recruitmentStatus
            );
        } catch (IllegalArgumentException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
            return "redirect:/studies/" + id + "/edit";
        }

        return "redirect:/studies/" + id;
    }
}