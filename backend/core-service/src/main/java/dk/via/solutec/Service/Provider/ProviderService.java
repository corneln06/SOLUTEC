package dk.via.solutec.Service.Provider;

import dk.via.solutec.DTOs.Provider.CreateProviderDto;
import dk.via.solutec.DTOs.Provider.UpdateProviderDto;
import dk.via.solutec.Model.Provider;

import java.util.List;

public interface ProviderService {

    List<Provider> getAllProviders();
    Provider addProvider(CreateProviderDto provider);
    void updateProvider(String currentName, UpdateProviderDto request);
    void deleteProvider(String provider);
}
