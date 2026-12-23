package central.qa.backend.repository.groups;

import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

import central.qa.backend.entity.groups.Groups;

@Repository 
public interface GroupRepository extends JpaRepository<Groups, UUID>, JpaSpecificationExecutor<Groups> {


}
