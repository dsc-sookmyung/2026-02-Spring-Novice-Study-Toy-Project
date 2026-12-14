package team.gdgocspring.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import team.gdgocspring.domain.Application;
import team.gdgocspring.domain.Study;
import team.gdgocspring.domain.User;

import java.util.Optional;

public interface ApplicationRepository
        extends JpaRepository<Application, Long> {

    Optional<Application> findByUserAndStudy(User user, Study study);

}