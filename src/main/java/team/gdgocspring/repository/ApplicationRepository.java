package team.gdgocspring.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import team.gdgocspring.domain.Application;

public interface ApplicationRepository
        extends JpaRepository<Application, Long> {
}
