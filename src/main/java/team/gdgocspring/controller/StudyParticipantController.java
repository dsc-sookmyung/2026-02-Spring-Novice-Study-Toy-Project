package team.gdgocspring.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.core.oidc.user.OidcUser;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import team.gdgocspring.service.StudyRecruitmentService;

@Controller
@RequiredArgsConstructor
public class StudyParticipantController {

    private final StudyRecruitmentService recruitmentService;

    // 최종 참여자 목록 화면
    @GetMapping("/studies/{id}/participants")
    public String participants(
            @PathVariable Long id,
            @AuthenticationPrincipal OidcUser account,
            Model model) {

        if (account == null) {
            return "redirect:/login";
        }

        model.addAttribute("participants",
                recruitmentService.findParticipants(
                        id, account.getSubject()));

        model.addAttribute("studyId", id);

        return "participants";
    }
}