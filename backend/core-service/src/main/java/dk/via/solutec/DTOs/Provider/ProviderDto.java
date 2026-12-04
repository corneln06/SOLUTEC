package dk.via.solutec.DTOs.Provider;

import dk.via.solutec.Model.Provider;

public record ProviderDto(String provider) {

    public static ProviderDto from(Provider entity) {
        return new ProviderDto(entity.getProviderName());
    }
}
