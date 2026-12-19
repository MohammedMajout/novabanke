package parametre.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import parametre.entity.AppParameter;

public interface AppParameterRepository extends JpaRepository<AppParameter, String> {



}
