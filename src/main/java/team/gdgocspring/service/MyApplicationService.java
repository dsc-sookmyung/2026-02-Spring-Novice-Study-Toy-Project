package team.gdgocspring.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import team.gdgocspring.domain.Application;
import team.gdgocspring.domain.ApplicationStatus;
import team.gdgocspring.repository.ApplicationRepository;

import java.util.List;

@Service
public class MyApplicationService {

    private final ApplicationRepository applicationRepository;

    public MyApplicationService(ApplicationRepository applicationRepository) {
        this.applicationRepository = applicationRepository;
    }

    // 내 신청 내역 조회 및 상태별 필터링
    @Transactional(readOnly = true)
    public List<Application> findMyApplications(String userId, String status) {

        // 상태를 선택하지 않은 경우 전체 조회
        if (status == null || status.isBlank()) {
            return applicationRepository.findMyApplications(userId);
        }

        // 선택한 신청 상태에 해당하는 내역 조회
        ApplicationStatus applicationStatus;

        try {
            applicationStatus = ApplicationStatus.valueOf(status);
        } catch (IllegalArgumentException e) {
            return applicationRepository.findMyApplications(userId);
        }

        return applicationRepository.findMyApplicationsByStatus(
                userId, applicationStatus);
    }
}