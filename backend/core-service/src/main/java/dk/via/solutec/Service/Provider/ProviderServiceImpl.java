package dk.via.solutec.Service.Provider;

import dk.via.solutec.DTOs.Provider.CreateProviderDto;
import dk.via.solutec.DTOs.Provider.UpdateProviderDto;
import dk.via.solutec.Model.ProjectStep;
import dk.via.solutec.Model.Provider;
import dk.via.solutec.Repository.ProjectStepRepository;
import dk.via.solutec.Repository.ProviderRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ProviderServiceImpl implements ProviderService {

    private final ProviderRepository providerRepository;
    private final ProjectStepRepository projectStepRepository;

    @Override
    public List<Provider> getAllProviders() {
        return providerRepository.findAll();
    }

    @Override
    public Provider addProvider(CreateProviderDto request) {
        if (isBlank(request.provider())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Provider name is required");
        }

        if (providerRepository.existsByProviderName(request.provider())){
            throw new ResponseStatusException(HttpStatus.CONFLICT, "A provider with this name already exists");
        }
        Provider provider = new Provider(request.provider());
        return providerRepository.save(provider);

    }

    @Transactional
    public void updateProvider(String currentName, UpdateProviderDto request) {
        Provider existing = providerRepository.findAll().stream()
                .filter(l -> l.getProviderName().equalsIgnoreCase(currentName))
                .findFirst()
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Provider not found"));

        String newName = request.provider() == null ? "" : request.provider().trim();
        if (newName.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Provider name is required");
        }

        boolean nameTaken = providerRepository.findAll().stream()
                .anyMatch(l -> l.getProviderName().equalsIgnoreCase(newName)
                        && !l.getProviderName().equals(existing.getProviderName()));
        if (nameTaken) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "A provider with this name already exists");
        }

        if (newName.equals(existing.getProviderName())) {
            providerRepository.save(existing);
        } else {
            Provider renamed = providerRepository.save(new Provider(newName));
            for (ProjectStep step : projectStepRepository.getAllByProvider(existing)) {
                step.setProvider(renamed);
            }
            projectStepRepository.flush();
            providerRepository.delete(existing);
        }
    }

    @Override
    public void deleteProvider(String provider) {
        if (!providerRepository.existsById(provider)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Provider not found");
        }
        providerRepository.deleteById(provider);
    }

    private static boolean isBlank(String value) {
        return value == null || value.isBlank();
    }
}
