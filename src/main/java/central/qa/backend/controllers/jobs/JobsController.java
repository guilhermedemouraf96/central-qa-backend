package central.qa.backend.controllers.jobs;

import java.util.List;

import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import central.qa.backend.dto.DataApiResponseDTO;
import central.qa.backend.dto.ResponseWrapperDTO;
import central.qa.backend.dto.jobs.JobDataResponseDTO;
import central.qa.backend.dto.jobs.JobsRequestDTO;
import central.qa.backend.service.jobs.JobsService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;

@RestController 
@RequestMapping ("/jobs")
@Tag(name = "Jobs", description = "Operações de cadastro e consulta de jobs")
public class JobsController {
    private final JobsService jobsService;

    public JobsController(JobsService jobsService) {
        this.jobsService = jobsService;
    }

    @PostMapping ("/create")
    @Operation(summary = "Cadastrar job")
    @SecurityRequirement(name = "bearerAuth")
    public ResponseWrapperDTO cadastrarJob(
            @Valid @RequestBody JobsRequestDTO requestDTO,
            @AuthenticationPrincipal Jwt jwt) {
        return jobsService.cadastrarJob(requestDTO, isAdmin(jwt));
    }

    @GetMapping("/list")
    @Operation(summary = "Listar jobs")
    public DataApiResponseDTO<List<JobDataResponseDTO>> listarTodosJobs() {
        return jobsService.listarTodosJobs();
    }

    @GetMapping("/list/{id}")
    @Operation(summary = "Consultar job por ID")
    @SecurityRequirement(name = "bearerAuth")
    public DataApiResponseDTO<JobDataResponseDTO> listarJobPorId(
            @PathVariable Long id) {
        return jobsService.listarJobPorId(id);
    }

    @DeleteMapping("/delete/{id}")
    @Operation(summary = "Excluir job")
    @SecurityRequirement(name = "bearerAuth")
    public DataApiResponseDTO<JobDataResponseDTO> excluirJob(
            @PathVariable Long id,
            @AuthenticationPrincipal Jwt jwt) {
        return jobsService.excluirJob(id, isAdmin(jwt));
    }

    private boolean isAdmin(Jwt jwt) {
        List<String> roles = jwt.getClaimAsStringList("roles");
        return roles != null && roles.contains("ROLE_ADMIN");
    }

}
