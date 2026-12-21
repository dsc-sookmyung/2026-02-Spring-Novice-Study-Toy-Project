package team.gdgocspring.controller;

import org.springframework.beans.factory.ObjectProvider;
import org.springframework.security.oauth2.client.registration.ClientRegistrationRepository;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.core.oidc.user.OidcUser;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;

import team.gdgocspring.domain.Study;
import team.gdgocspring.dto.AddStudyRequest;
import team.gdgocspring.repository.StudyRepository;
import team.gdgocspring.service.StudyService;
import team.gdgocspring.service.MyApplicationService;
import team.gdgocspring.service.StudyRecruitmentService;

import java.util.List;

@Controller
public class StudyViewController {

    private final ObjectProvider<ClientRegistrationRepository> registrations;
    private final StudyService studyService;
    private final StudyRepository studyRepository;
    private final MyApplicationService myApplicationService;
    private final StudyRecruitmentService recruitmentService;

    public StudyViewController(
            ObjectProvider<ClientRegistrationRepository> registrations,
            StudyService studyService,
            StudyRepository studyRepository,
            MyApplicationService myApplicationService,
            StudyRecruitmentService recruitmentService) {

        this.registrations = registrations;
        this.studyService = studyService;
        this.studyRepository = studyRepository;
        this.myApplicationService = myApplicationService;
        this.recruitmentService = recruitmentService;
    }

    // 스터디 등록 처리
    @PostMapping("/studies")
    public String saveStudy(
            @ModelAttribute AddStudyRequest request,
            @AuthenticationPrincipal OidcUser account) {

        studyService.save(request, account);

        return "redirect:/studies";
    }

    // 스터디 목록 화면
    @GetMapping({"/", "/studies"})
    public String list(
            @RequestParam(defaultValue = "") String keyword,
            @RequestParam(defaultValue = "") String status,
            @RequestParam(defaultValue = "latest") String sort,
            Model model) {

        List<Study> studies =
                studyService.searchStudies(keyword, status, sort);

        model.addAttribute("studies", studies);
        model.addAttribute("participantCounts",
                recruitmentService.getParticipantCounts(studies));

        model.addAttribute("keyword", keyword);
        model.addAttribute("status", status);
        model.addAttribute("sort", sort);

        return "studyList";
    }

    // 스터디 상세 화면
    @GetMapping("/studies/{id}")
    public String detail(
            @PathVariable Long id,
            @AuthenticationPrincipal OidcUser account,
            Model model) {

        Study study = studyRepository.findById(id)
                .orElseThrow(() ->
                        new IllegalArgumentException("스터디를 찾을 수 없습니다."));

        boolean isLeader = account != null &&
                study.getLeader().getGoogleSubject()
                        .equals(account.getSubject());

        model.addAttribute("study", study);
        model.addAttribute("currentParticipants",
                recruitmentService.getCurrentParticipants(id));
        model.addAttribute("isLeader", isLeader);

        return "studyDetail";
    }

    // 스터디 등록 화면
    @GetMapping("/studies/new")
    public String create(Model model) {
        model.addAttribute("editing", false);
        return "studyForm";
    }

    // 스터디 신청자 관리 화면
    @GetMapping("/studies/{id}/applicants")
    public String applicants(
            @PathVariable Long id,
            @AuthenticationPrincipal OidcUser account,
            Model model) {

        // 1. 로그인 여부 확인
        if (account == null) {
            return "redirect:/login";
        }

        // 2. 스터디 조회
        Study study = studyRepository.findById(id)
                .orElseThrow(() ->
                        new IllegalArgumentException("스터디를 찾을 수 없습니다."));

        // 3. 스터디장 권한 확인
        if (!study.getLeader().getGoogleSubject()
                .equals(account.getSubject())) {
            throw new org.springframework.security.access.AccessDeniedException(
                    "스터디장만 신청자를 관리할 수 있습니다.");
        }

        // 4. 현재 스터디 ID 전달
        model.addAttribute("studyId", id);

        return "applicants";
    }

    // 마이페이지 및 내 신청 내역 조회
    @GetMapping("/mypage")
    public String myPage(
            @AuthenticationPrincipal OidcUser account,
            @RequestParam(defaultValue = "") String status,
            Model model) {

        if (account == null) {
            return "redirect:/login";
        }

        model.addAttribute("applications",
                myApplicationService.findMyApplications(
                        account.getSubject(), status));

        model.addAttribute("status", status);

        return "myPage";
    }

    // 로그인 화면
    @GetMapping("/login")
    public String login(Model model) {
        model.addAttribute(
                "googleEnabled",
                registrations.getIfAvailable() != null
        );
        return "login";
    }
}