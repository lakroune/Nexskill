package youcode.ma.Nexskill.services;

import youcode.ma.Nexskill.dto.requests.ProjetRequest;
import youcode.ma.Nexskill.dto.responses.ProjetResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import youcode.ma.Nexskill.enums.StatutProjet;

public interface ProjetService {

    ProjetResponse create(ProjetRequest request);

    Page<ProjetResponse> findAll(StatutProjet statut, String search, Pageable pageable);
}
