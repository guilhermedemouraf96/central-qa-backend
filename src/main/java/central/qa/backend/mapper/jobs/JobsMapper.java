package central.qa.backend.mapper.jobs;


import org.springframework.stereotype.Component;

import central.qa.backend.dto.DataApiResponseDTO;
import central.qa.backend.dto.ResponseTransactionStatusDTO;
import central.qa.backend.dto.ResponseWrapperDTO;
import central.qa.backend.dto.jobs.JobDataResponseDTO;
import central.qa.backend.dto.jobs.JobsRequestDTO;
import central.qa.backend.entity.jobs.Jobs;

@Component 
public class JobsMapper {


    public Jobs toEntity(JobsRequestDTO dto) {
        if (dto == null) {
            return null;
        }
        Jobs jobs = new Jobs();
        jobs.setName(dto.name());
        jobs.setDescription(dto.description());
        return jobs;
    }

    public ResponseWrapperDTO toResponseDTO(Jobs jobs) {
        if(jobs == null) {
            return null;
        }

        ResponseTransactionStatusDTO<Long> statusDTO = new ResponseTransactionStatusDTO<>();
        statusDTO.setStatus(true);
        statusDTO.setId(jobs.getId());
        ResponseWrapperDTO responseWrapper = new ResponseWrapperDTO();
        responseWrapper.setResponse(statusDTO);
        return responseWrapper;
    }

    public JobDataResponseDTO toJobDataDTO(Jobs jobs) {
        return new JobDataResponseDTO(
                jobs.getId(),
                jobs.getName(),
                jobs.getDescription()
        );
    }

    public DataApiResponseDTO<JobDataResponseDTO> toJobDataResponseDTO(Jobs jobs) {
        return toApiResponseDTO(toJobDataDTO(jobs));
    }

    public <T> DataApiResponseDTO<T> toApiResponseDTO(T data) {
        ResponseTransactionStatusDTO<Long> statusDTO = new ResponseTransactionStatusDTO<>();
        statusDTO.setStatus(true);
        return new DataApiResponseDTO<>(statusDTO, data);
    }
}
