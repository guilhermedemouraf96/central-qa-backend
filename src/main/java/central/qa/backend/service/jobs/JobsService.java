package central.qa.backend.service.jobs;

import java.util.List;

import org.springframework.stereotype.Service;

import central.qa.backend.dto.DataApiResponseDTO;
import central.qa.backend.dto.ResponseWrapperDTO;
import central.qa.backend.dto.jobs.JobDataResponseDTO;
import central.qa.backend.dto.jobs.JobsRequestDTO;
import central.qa.backend.entity.jobs.Jobs;
import central.qa.backend.exception.ConflitoException;
import central.qa.backend.exception.EntidadeNaoProcessavelException;
import central.qa.backend.exception.ForbiddenException;
import central.qa.backend.mapper.jobs.JobsMapper;
import central.qa.backend.repository.jobs.JobsRepository;


@Service 
public class JobsService {

    private final JobsRepository jobsRepository;
    private final JobsMapper jobsMapper;

    public JobsService(
            JobsRepository jobsRepository,
            JobsMapper jobsMapper) {
        this.jobsRepository = jobsRepository;
        this.jobsMapper = jobsMapper;
    }

    public ResponseWrapperDTO cadastrarJob(JobsRequestDTO requestDTO, boolean admin) {
        requireAdmin(admin);
        // 1 - Verifica se o jobs já tem o mesmo nome cadastrado
        if (jobsRepository.existsByNameIgnoreCase(requestDTO.name())) {
            throw new ConflitoException("Título do job já cadastrado");
        }
        // 2 - Cria a entidade Jobs a partir do DTO (Envia o body requestDTO para o Mapper)
        Jobs job = jobsMapper.toEntity(requestDTO);
        
        // 3 - Salva o job no banco de dados e retorna o DTO de resposta (Envia a entidade Jobs para o Mapper e retorna o DTO de resposta)
        return jobsMapper.toResponseDTO(jobsRepository.save(job));
    }

    public DataApiResponseDTO<List<JobDataResponseDTO>> listarTodosJobs() {
        List<Jobs> jobsList = jobsRepository.findAll();
        if (jobsList.isEmpty()) {
            throw new EntidadeNaoProcessavelException("Nenhum job encontrado");
        }
        List<JobDataResponseDTO> jobsDTO = jobsList.stream()
                .map(jobsMapper::toJobDataDTO)
                .toList();
        return jobsMapper.toApiResponseDTO(jobsDTO);
    }
    
    public DataApiResponseDTO<JobDataResponseDTO> listarJobPorId(
            Long id) {
        Jobs job = jobsRepository.findById(id)
                .orElseThrow(() -> new EntidadeNaoProcessavelException("Nenhum job encontrado com o ID: " + id));
        return jobsMapper.toJobDataResponseDTO(job);
    }

    public DataApiResponseDTO<JobDataResponseDTO> excluirJob(
            Long id,
            boolean admin) {
        requireAdmin(admin);
        Jobs job = jobsRepository.findById(id)
                .orElseThrow(() -> new EntidadeNaoProcessavelException("Nenhum job encontrado com o ID: " + id));
        jobsRepository.delete(job);
        return jobsMapper.toJobDataResponseDTO(job);
    }
    
    private void requireAdmin(boolean admin) {
        if (!admin) {
            throw new ForbiddenException("Apenas administradores podem cadastrar ou excluir jobs");
        }
    }

}
