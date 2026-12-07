package dk.via.solutec.Controller;

import dk.via.solutec.DTOs.Provider.CreateProviderDto;
import dk.via.solutec.DTOs.Provider.ProviderDto;
import dk.via.solutec.DTOs.Provider.UpdateProviderDto;
import dk.via.solutec.Model.Provider;
import dk.via.solutec.Service.Provider.ProviderService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.List;

@CrossOrigin("*")
@RestController
@RequestMapping("/api/v1/provider")
@RequiredArgsConstructor
@Tag(name = "Provider", description = "Admin: create and remove providers")
public class ProviderController {

    private final ProviderService providerService;

    @Operation(summary = "Get all providers")
    @GetMapping
    public List<ProviderDto> getAll() {
        return providerService.getAllProviders().stream()
                .map(ProviderDto::from)
                .toList();
    }

    @Operation(summary = "Create a provider")
    @PostMapping
    public ResponseEntity<ProviderDto> create(@RequestBody CreateProviderDto request) {
        Provider created = providerService.addProvider(request);
        URI provider = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}").buildAndExpand(created.getProviderName()).toUri();
        return ResponseEntity.created(provider).body(ProviderDto.from(created));
    }

    @Operation(summary = "Update a provider")
    @PutMapping("/{provider}")
    public ResponseEntity<Void> update(@PathVariable String provider, @RequestBody UpdateProviderDto request) {
        providerService.updateProvider(provider, request);
        return ResponseEntity.noContent().build();
    }

    @Operation(summary = "Delete a provider")
    @DeleteMapping("/{provider}")
    public ResponseEntity<Void> delete(@PathVariable String provider) {
        providerService.deleteProvider(provider);
        return ResponseEntity.noContent().build();
    }
}
