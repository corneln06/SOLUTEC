package dk.via.solutec.Service.Provider;

import dk.via.solutec.DTOs.Provider.CreateProviderDto;
import dk.via.solutec.Model.Provider;
import dk.via.solutec.Repository.ProjectStepRepository;
import dk.via.solutec.Repository.ProviderRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.function.Executable;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ProviderServiceImplTest {

    @Mock
    private ProviderRepository providerRepository;
    @Mock
    private ProjectStepRepository projectStepRepository;

    private ProviderServiceImpl providerService;

    @BeforeEach
    void setUp() {
        providerService = new ProviderServiceImpl(providerRepository, projectStepRepository);
    }

    private void saveReturnsWhatItGets() {
        when(providerRepository.save(any(Provider.class))).thenAnswer(invocation -> invocation.getArgument(0));
    }

    private HttpStatusCode statusOf(Executable action) {
        return assertThrows(ResponseStatusException.class, action).getStatusCode();
    }

    @Test
    @DisplayName("PRV_S01 Zero: no providers gives an empty list")
    void getAllProviders_none_returnsEmptyList() {
        when(providerRepository.findAll()).thenReturn(List.of());

        assertTrue(providerService.getAllProviders().isEmpty());
    }

    @Test
    @DisplayName("PRV_S02 Zero: an empty provider name is rejected")
    void addProvider_emptyName_returnsBadRequest() {
        assertEquals(HttpStatus.BAD_REQUEST, statusOf(() -> providerService.addProvider(new CreateProviderDto(""))));
        verify(providerRepository, never()).save(any(Provider.class));
    }

    @Test
    @DisplayName("PRV_S03 One: a new provider is saved")
    void addProvider_valid_savesIt() {
        when(providerRepository.existsByProviderName("SolarParts")).thenReturn(false);
        saveReturnsWhatItGets();

        Provider created = providerService.addProvider(new CreateProviderDto("SolarParts"));

        assertEquals("SolarParts", created.getProviderName());
        verify(providerRepository).save(any(Provider.class));
    }

    @Test
    @DisplayName("PRV_S04 One: an existing provider is deleted")
    void deleteProvider_existing_deletesIt() {
        when(providerRepository.existsById("SolarParts")).thenReturn(true);

        providerService.deleteProvider("SolarParts");

        verify(providerRepository).deleteById("SolarParts");
    }

    @Test
    @DisplayName("PRV_S05 Many: all providers are returned")
    void getAllProviders_many_returnsAll() {
        when(providerRepository.findAll()).thenReturn(List.of(
                new Provider("SolarParts"), new Provider("SteelCo"), new Provider("GlassDK")));

        assertEquals(3, providerService.getAllProviders().size());
    }

    @Test
    @DisplayName("PRV_S06 Boundary: a provider name with only spaces is rejected")
    void addProvider_blankName_returnsBadRequest() {
        assertEquals(HttpStatus.BAD_REQUEST, statusOf(() -> providerService.addProvider(new CreateProviderDto("   "))));
    }

    @Test
    @DisplayName("PRV_S07 Exceptions: a provider that already exists gives 409")
    void addProvider_duplicate_returnsConflict() {
        when(providerRepository.existsByProviderName("SolarParts")).thenReturn(true);

        assertEquals(HttpStatus.CONFLICT, statusOf(() -> providerService.addProvider(new CreateProviderDto("SolarParts"))));
        verify(providerRepository, never()).save(any(Provider.class));
    }

    @Test
    @DisplayName("PRV_S08 Exceptions: deleting an unknown provider gives 404")
    void deleteProvider_unknown_returnsNotFound() {
        when(providerRepository.existsById("Nobody")).thenReturn(false);

        assertEquals(HttpStatus.NOT_FOUND, statusOf(() -> providerService.deleteProvider("Nobody")));
        verify(providerRepository, never()).deleteById(anyString());
    }
}
