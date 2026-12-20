package team.gdgocspring.controller;

import org.springframework.beans.factory.ObjectProvider;
import org.springframework.http.HttpStatus;
import org.springframework.security.oauth2.client.registration.ClientRegistrationRepository;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.server.ResponseStatusException;
import team.gdgocspring.domain.ApplicationStatus;
import team.gdgocspring.domain.Study;
import team.gdgocspring.dto.MyApplicationResponse;
import team.gdgocspring.dto.StudyListViewResponse;
import team.gdgocspring.dto.StudyResponse;
import team.gdgocspring.dto.StudyViewResponse;
import team.gdgocspring.service.StudyApplicationService;
import team.gdgocspring.service.StudyService;

import java.util.List;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;
import team.gdgocspring.domain.Study;
import team.gdgocspring.service.StudyService;

import java.security.Principal;

@Controller
public class StudyViewController {
    private final ObjectProvider<ClientRegistrationRepository> registrations;
    private final StudyService studyService;
    private final StudyApplicationService applicationService;

    public StudyViewController(
            ObjectProvider<ClientRegistrationRepository> registrations,
            StudyService studyService,
            StudyApplicationService applicationService) {

        this.registrations = registrations;
        this.studyService = studyService;
        this.applicationService = applicationService;
    }

    @GetMapping({"/", "/studies"})
    public String getStudies(@RequestParam(required = false) String keyword,
                             @RequestParam(required = false) String status,
                             Model model) {

        List<StudyListViewResponse> studies = studyService.search(keyword, status).stream()
                .map(study -> new StudyListViewResponse(study, applicationService.getCurrentCount(study.getId())))
                .toList();
        model.addAttribute("studies", studies);

        return "studyList";
    }

    @GetMapping("/studies/{id}")
    public String getStudy(
            @PathVariable Long id,
            Principal principal,
            Model model) {

        Study study = studyService.findById(id);

        model.addAttribute("study", new StudyViewResponse(study));

        boolean owner = principal != null
                && study.getLeaderId().equals(principal.getName());

        model.addAttribute("owner", owner);

        model.addAttribute("currentCount", applicationService.getCurrentCount(id));

        ApplicationStatus status = principal == null
                ? null
                : applicationService.getApplicationStatus(
                id, principal.getName());

        model.addAttribute("applicationStatus",
                status == null ? null : status.name());

        return "studyDetail";
    }

    @GetMapping("/studies/new")
    public String create(@RequestParam(name = "id", required = false) Long id, Principal principal, Model model) {
        model.addAttribute("editing", id != null);

        if (id != null) {
            Study study = studyService.findForEdit(id, principal.getName());
            model.addAttribute("study", study);
        }

        return "studyForm";
    }

    @GetMapping("/studies/{id}/applicants")
    public String applicants(
            @PathVariable("id") Long id,
            Principal principal,
            Model model) {

        try {
            model.addAttribute(
                    "applicants",
                    applicationService.getApplicants(
                            id, principal.getName(),null));

        } catch (IllegalArgumentException e) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND, e.getMessage(), e);
        }

        model.addAttribute("studyId", id);

        return "applicants";
    }
    @GetMapping("/mypage")
    public String myPage(Model model, Principal principal) {
        List<StudyListViewResponse> studies = studyService.findMyStudies(principal.getName()).stream()
                .map(study -> new StudyListViewResponse(study, applicationService.getCurrentCount(study.getId())))
                .toList();
        model.addAttribute("mystudies", studies);

        List<MyApplicationResponse> applications = studyService.findMyApplications(principal.getName());
        model.addAttribute("myapplications", applications);

        return "myPage";
    }

    @GetMapping("/login")
    public String login(Model model) {
        model.addAttribute("googleEnabled", registrations.getIfAvailable() != null);
        return "login";
    }


}
