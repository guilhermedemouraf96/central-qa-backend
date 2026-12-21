package central.qa.backend.repository.jobs;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

import central.qa.backend.entity.jobs.Jobs;

@Repository 
public interface JobsRepository extends JpaRepository<Jobs, Long>, JpaSpecificationExecutor<Jobs> {

    boolean existsByNameIgnoreCase(String name);
    Optional<Jobs> findByNameIgnoreCase(String name);
    Optional<Jobs> findById(Long id);
}
