package central.qa.backend.controllers.jobs;

import static org.junit.jupiter.api.Assertions.assertSame;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.Instant;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.oauth2.jwt.Jwt;

import central.qa.backend.dto.ResponseWrapperDTO;
import central.qa.backend.dto.DataApiResponseDTO;
import central.qa.backend.dto.jobs.JobDataResponseDTO;
import central.qa.backend.dto.jobs.JobsRequestDTO;
import central.qa.backend.service.jobs.JobsService;

@ExtendWith(MockitoExtension.class)
class JobsControllerTest {

    @Mock
    private JobsService jobsService;

    @InjectMocks
    private JobsController jobsController;

    @Test
    void createForwardsAdminRoleToTheService() {
        JobsRequestDTO request = new JobsRequestDTO("Analyst", "Quality assurance analyst");
        Jwt adminJwt = jwt(List.of("ROLE_ADMIN"));
        ResponseWrapperDTO response = new ResponseWrapperDTO();
        when(jobsService.cadastrarJob(request, true)).thenReturn(response);

        assertSame(response, jobsController.cadastrarJob(request, adminJwt));

        verify(jobsService).cadastrarJob(request, true);
    }

    @Test
    void deleteForwardsAdminRoleToTheService() {
        Jwt adminJwt = jwt(List.of("ROLE_ADMIN"));
        DataApiResponseDTO<JobDataResponseDTO> response = new DataApiResponseDTO<>();
        when(jobsService.excluirJob(7L, true)).thenReturn(response);

        assertSame(response, jobsController.excluirJob(7L, adminJwt));

        verify(jobsService).excluirJob(7L, true);
    }

    private Jwt jwt(List<String> roles) {
        Instant now = Instant.now();
        return Jwt.withTokenValue("signed-token")
                .header("alg", "HS256")
                .subject("admin@example.com")
                .claim("roles", roles)
                .issuedAt(now)
                .expiresAt(now.plusSeconds(900))
                .build();
    }
}