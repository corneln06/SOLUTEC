package dk.via.solutec.Repository;

import dk.via.solutec.Model.Provider;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface ProviderRepository  extends JpaRepository<Provider, String> {

    boolean existsByProviderName(String provider);
}
