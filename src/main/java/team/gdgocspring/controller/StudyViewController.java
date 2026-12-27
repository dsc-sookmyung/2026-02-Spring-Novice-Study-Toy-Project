package team.gdgocspring.controller;

import org.springframework.beans.factory.ObjectProvider;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.client.registration.ClientRegistrationRepository;
import org.springframework.security.oauth2.core.oidc.user.OidcUser;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import team.gdgocspring.domain.ApplicationStatus;
import team.gdgocspring.domain.Study;
import team.gdgocspring.domain.StudyApplication;
import team.gdgocspring.domain.User;
import team.gdgocspring.service.StudyApplicationService;
import team.gdgocspring.service.StudyService;
import team.gdgocspring.service.UserService;
import team.gdgocspring.service.StudyBookmarkService;

import java.util.List;

@Controller
public class StudyViewController {
    private final ObjectProvider<ClientRegistrationRepository> registrations;
    private final StudyService studyService;
    private final UserService userService;
    private final StudyApplicationService studyApplicationService;
    private final StudyBookmarkService bookmarkService;

    // 생성자
    public StudyViewController(
            ObjectProvider<ClientRegistrationRepository> registrations,
            StudyService studyService,
            UserService userService,
            StudyApplicationService studyApplicationService,
            StudyBookmarkService bookmarkService
    ) {
        this.registrations = registrations;
        this.studyService = studyService;
        this.userService = userService;
        this.studyApplicationService = studyApplicationService;
        this.bookmarkService = bookmarkService;
    }
    //스터디 목록 조회
    @GetMapping({"/", "/studies"})
    public String list(Model model, @RequestParam(required = false) String keyword, @RequestParam(required = false) String status) {
        List<Study> studyList = studyService.searchStudies(keyword, status);
        model.addAttribute("studies", studyList);
        return "studyList";
    }
    //스터디 상세 조회
    @GetMapping("/studies/{id}")
    public String detail(@PathVariable Integer id, @AuthenticationPrincipal OidcUser account, Model model) {
        Study study = studyService.getStudy(id);
        boolean isOwner = account != null && study.getOwner().getGoogleSubject().equals(account.getSubject());
        int currentParticipantCount = studyService.getCurrentParticipantCount(study);
        boolean isBookmarked = false;

        StudyApplication myApplication = null;
        if (account != null && !isOwner) {
            User currentUser = userService.getUser(account.getSubject());
            myApplication = studyApplicationService.getActiveApplication(study, currentUser).orElse(null);
        }

        if (account != null) {
            User currentUser = userService.getUser(account.getSubject());
            isBookmarked = bookmarkService.isBookmarked(study, currentUser);        }

        model.addAttribute("study", study);
        model.addAttribute("isOwner", isOwner);//스터디장에게만 수정 삭제 버튼 보임
        model.addAttribute("currentParticipantCount", currentParticipantCount);
        model.addAttribute("myApplication", myApplication);
        model.addAttribute("isBookmarked", isBookmarked);

        return "studyDetail";
    }

    // 모집 마감 처리
    @PostMapping("/studies/{id}/close")
    public String closeStudy(@PathVariable Integer id,
                             @AuthenticationPrincipal OidcUser account) {
        User currentUser = userService.getUser(account.getSubject());
        studyService.closeStudy(id, currentUser);
        return "redirect:/studies/" + id;
    }

    // 모집 재오픈 처리
    @PostMapping("/studies/{id}/reopen")
    public String reopenStudy(@PathVariable Integer id,
                              @AuthenticationPrincipal OidcUser account) {
        User currentUser = userService.getUser(account.getSubject());
        studyService.reopenStudy(id, currentUser);
        return "redirect:/studies/" + id;
    }

    //스터디 상세 페이지에서 참가 신청 처리
    @PostMapping("/studies/{id}/apply")
    public String applyStudy(@PathVariable Integer id,
                             @AuthenticationPrincipal OidcUser account) {
        User currentUser = userService.getUser(account.getSubject());
        studyApplicationService.apply(id, currentUser);
        return "redirect:/studies/" + id;
    }
    //신청 내역 취소 처리 후 원래 보던 페이지(마이페이지 또는 스터디 상세 페이지)로 리다이렉트
    @PostMapping("/applications/{applicationId}/cancel")
    public String cancelApplication(@PathVariable Integer applicationId,
                                    @RequestParam(defaultValue = "/mypage") String redirectUrl,
                                    @AuthenticationPrincipal OidcUser account) {
        User currentUser = userService.getUser(account.getSubject());
        studyApplicationService.cancel(applicationId, currentUser);
        return "redirect:" + redirectUrl;
    }

    @GetMapping("/studies/new")
    public String create(Model model) {
        model.addAttribute("editing", false);
        return "studyForm";
    }

    @GetMapping("/studies/{id}/edit")
    public String edit(@PathVariable Integer id,
                       @AuthenticationPrincipal OidcUser account,
                       Model model) {
        Study study = studyService.getStudy(id);
        User currentUser = userService.getUser(account.getSubject());

        // URL 직접 입력으로 남의 수정 페이지에 들어오는 것 차단
        if (!study.getOwner().getGoogleSubject().equals(currentUser.getGoogleSubject())) {
            throw new IllegalArgumentException("스터디장만 수정할 수 있습니다.");
        }

        model.addAttribute("editing", true);
        model.addAttribute("study", study);
        return "studyForm";
    }
    //수정 처리 메서드
    @PostMapping("/studies/{id}/edit")
    public String updateStudy(@PathVariable Integer id,
                              @RequestParam String title,
                              @RequestParam String description,
                              @RequestParam int capacity,
                              @AuthenticationPrincipal OidcUser account) {
        User currentUser = userService.getUser(account.getSubject());
        studyService.updateStudy(id, title, description, capacity, currentUser);
        return "redirect:/studies/" + id;
    }
    //삭제 처리 메서드
    @PostMapping("/studies/{id}/delete")
    public String deleteStudy(@PathVariable Integer id,
                              @AuthenticationPrincipal OidcUser account) {
        User currentUser = userService.getUser(account.getSubject());
        studyService.deleteStudy(id, currentUser);
        return "redirect:/studies";
    }


    @GetMapping("/studies/{id}/applicants")
    public String applicants(
            @PathVariable Integer id,
            @AuthenticationPrincipal OidcUser account,
            @RequestParam(required = false) ApplicationStatus status,
            @RequestParam(defaultValue = "false") boolean finalParticipants,
            Model model
    ) {
        // 로그인한 사용자 조회
        User currentUser = userService.getUser(account.getSubject());

        // 스터디 조회
        Study study = studyService.getStudy(id);

        // 신청자 목록 조회
        if (finalParticipants) {
            status = ApplicationStatus.APPROVED;
        }
        List<StudyApplication> applications =
                studyApplicationService.getApplications(id, status, currentUser);

        // Model에 study, applications, selectedStatus 전달
        model.addAttribute("study", study);
        model.addAttribute("applications", applications);
        model.addAttribute("selectedStatus", status);
        model.addAttribute("finalParticipants", finalParticipants);
        return "applicants";
    }

    @GetMapping("/mypage")
    public String myPage(@AuthenticationPrincipal OidcUser account, Model model) {
        User currentUser = userService.getUser(account.getSubject());
        List<StudyApplication> myApplications = studyApplicationService.getMyApplications(currentUser);
        List<Study> ownedStudies = studyService.getAllStudies().stream()
                .filter(study -> study.getOwner().getGoogleSubject().equals(currentUser.getGoogleSubject()))
                .toList();

        model.addAttribute("applications", myApplications);
        model.addAttribute("ownedStudies", ownedStudies);
        model.addAttribute("bookmarkedStudies", bookmarkService.getMyBookmarks(currentUser));
        return "myPage";
    }

    @GetMapping("/login")
    public String login(Model model) {
        model.addAttribute("googleEnabled", registrations.getIfAvailable() != null);
        return "login";
    }

    @PostMapping("/studies")
    public String registerStudy(
            @RequestParam String title,
            @RequestParam String description,
            @RequestParam int capacity,
            @AuthenticationPrincipal OidcUser account
    ) {
        User owner = userService.getUser(account.getSubject());
        Study savedStudy = studyService.createStudy(title, description, capacity, owner);
        return "redirect:/studies/" + savedStudy.getStudyId();
    }

    @PostMapping("/applications/{applicationId}/approve")
    public String approveApplication(
            @PathVariable Integer applicationId,
            @RequestParam Integer studyId,
            @AuthenticationPrincipal OidcUser account,
            org.springframework.web.servlet.mvc.support.RedirectAttributes redirectAttributes
    ) {
        User currentUser = userService.getUser(account.getSubject());

        try {
            Integer approvedStudyId =
                    studyApplicationService.approve(applicationId, currentUser);

            return "redirect:/studies/" + approvedStudyId + "/applicants";
        } catch (IllegalStateException e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());

            return "redirect:/studies/" + studyId + "/applicants";
        }
    }

    @PostMapping("/applications/{applicationId}/reject")
    public String rejectApplication(
            @PathVariable Integer applicationId,
            @AuthenticationPrincipal OidcUser account
    ) {
        // 로그인 사용자 조회
        User currentUser = userService.getUser(account.getSubject());

        // Service의 reject() 호출하고 스터디 ID 반환받기
        Integer studyId = studyApplicationService.reject(applicationId, currentUser);

        // 신청자 관리 페이지로 리다이렉트
        return "redirect:/studies/" + studyId + "/applicants";
    }
}