package central.qa.backend.service.jobs;

import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import central.qa.backend.dto.DataApiResponseDTO;
import central.qa.backend.dto.ResponseWrapperDTO;
import central.qa.backend.dto.jobs.JobDataResponseDTO;
import central.qa.backend.dto.jobs.JobsRequestDTO;
import central.qa.backend.entity.jobs.Jobs;
import central.qa.backend.exception.ForbiddenException;
import central.qa.backend.mapper.jobs.JobsMapper;
import central.qa.backend.repository.jobs.JobsRepository;

@ExtendWith(MockitoExtension.class)
class JobsServiceTest {

    @Mock
    private JobsRepository jobsRepository;

    @Mock
    private JobsMapper jobsMapper;

    private JobsService jobsService;

    @BeforeEach
    void setUp() {
        jobsService = new JobsService(jobsRepository, jobsMapper);
    }

    @Test
    void cadastrarJobRejectsNonAdminsBeforeRepositoryAccess() {
        assertThrows(ForbiddenException.class, () -> jobsService.cadastrarJob(request(), false));

        verify(jobsRepository, never()).existsByNameIgnoreCase("Analyst");
    }

    @Test
    void cadastrarJobPersistsJobForAdmins() {
        JobsRequestDTO request = request();
        Jobs job = new Jobs();
        ResponseWrapperDTO response = new ResponseWrapperDTO();
        when(jobsRepository.existsByNameIgnoreCase(request.name())).thenReturn(false);
        when(jobsMapper.toEntity(request)).thenReturn(job);
        when(jobsRepository.save(job)).thenReturn(job);
        when(jobsMapper.toResponseDTO(job)).thenReturn(response);

        assertSame(response, jobsService.cadastrarJob(request, true));

        verify(jobsRepository).save(job);
    }

    @Test
    void excluirJobRejectsNonAdminsBeforeLookingUpJob() {
        assertThrows(ForbiddenException.class, () -> jobsService.excluirJob(7L, false));

        verify(jobsRepository, never()).findById(7L);
    }

    @Test
    void excluirJobDeletesAndReturnsTheDeletedJobForAdmins() {
        Jobs job = new Jobs();
        DataApiResponseDTO<JobDataResponseDTO> response = new DataApiResponseDTO<>();
        when(jobsRepository.findById(7L)).thenReturn(Optional.of(job));
        when(jobsMapper.toJobDataResponseDTO(job)).thenReturn(response);

        assertSame(response, jobsService.excluirJob(7L, true));

        verify(jobsRepository).delete(job);
    }

    private JobsRequestDTO request() {
        return new JobsRequestDTO("Analyst", "Quality assurance analyst");
    }
}