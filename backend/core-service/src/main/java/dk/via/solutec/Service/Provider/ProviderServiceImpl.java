package dk.via.solutec.Service.Provider;

import dk.via.solutec.DTOs.Provider.CreateProviderDto;
import dk.via.solutec.Model.Provider;
import dk.via.solutec.Repository.ProviderRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ProviderServiceImpl implements ProviderService {

    private final ProviderRepository providerRepository;

    @Override
    public List<Provider> getAllProviders() {
        return providerRepository.findAll();
    }

    @Override
    public Provider addProvider(CreateProviderDto request) {
        if (isBlank(request.Provider())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Provider name is required");
        }

        if (providerRepository.existsByProviderName(request.Provider())){
            throw new ResponseStatusException(HttpStatus.CONFLICT, "A provider with this name already exists");
        }
        Provider provider = new Provider(request.Provider());
        return providerRepository.save(provider);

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
