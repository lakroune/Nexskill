package youcode.ma.Nexskill.services.impls;

import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import youcode.ma.Nexskill.dto.requests.ProjetRequest;
import youcode.ma.Nexskill.dto.responses.ProjetResponse;
import youcode.ma.Nexskill.entities.CahierDesCharges;
import youcode.ma.Nexskill.entities.Competence;
import youcode.ma.Nexskill.entities.Formateur;
import youcode.ma.Nexskill.entities.Promotion;
import youcode.ma.Nexskill.entities.Projet;
import youcode.ma.Nexskill.enums.StatutProjet;
import youcode.ma.Nexskill.exceptions.ResourceNotFoundException;
import youcode.ma.Nexskill.mappers.ProjetMapper;
import youcode.ma.Nexskill.repositories.CahierDesChargesRepository;
import youcode.ma.Nexskill.repositories.CompetenceRepository;
import youcode.ma.Nexskill.repositories.FormateurRepository;
import youcode.ma.Nexskill.repositories.ProjetRepository;
import youcode.ma.Nexskill.repositories.PromotionRepository;
import youcode.ma.Nexskill.services.ProjetService;

import java.util.Collections;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ProjetServiceImpl implements ProjetService {

    private final ProjetRepository projetRepository;
    private final FormateurRepository formateurRepository;
    private final CahierDesChargesRepository cahierDesChargesRepository;
    private final PromotionRepository promotionRepository;
    private final CompetenceRepository competenceRepository;

    @Override
    public ProjetResponse create(ProjetRequest request) {
        Formateur formateur = formateurRepository.findById(request.getFormateurId())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Formateur introuvable avec l'identifiant : " + request.getFormateurId()
                ));

        CahierDesCharges cahierDesCharges = request.getCahierDesChargesId() == null
                ? null
                : cahierDesChargesRepository.findById(request.getCahierDesChargesId())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Cahier des charges introuvable avec l'identifiant : " + request.getCahierDesChargesId()
                ));

        List<Promotion> promotions = request.getPromotionIds() == null
                ? Collections.emptyList()
                : request.getPromotionIds().stream().map(this::findPromotion).toList();

        List<Competence> competences = request.getCompetenceIds() == null
                ? Collections.emptyList()
                : request.getCompetenceIds().stream().map(this::findCompetence).toList();

        Projet projet = ProjetMapper.toEntity(request, formateur, cahierDesCharges, promotions, competences);
        return ProjetMapper.toResponse(projetRepository.save(projet));
    }

    @Override
    public Page<ProjetResponse> findAll(StatutProjet statut, String search, Pageable pageable) {
        String searchKeyword = search == null ? "" : search.trim();
        Specification<Projet> specification = (root, query, builder) -> builder.conjunction();

        if (statut != null) {
            specification = specification.and((root, query, builder) ->
                    builder.equal(root.get("statut"), statut));
        }

        if (!searchKeyword.isBlank()) {
            String pattern = "%" + searchKeyword.toLowerCase() + "%";
            specification = specification.and((root, query, builder) -> builder.or(
                    builder.like(builder.lower(root.get("titre")), pattern),
                    builder.like(builder.lower(root.get("description")), pattern)
            ));
        }

        return projetRepository.findAll(specification, pageable)
                .map(ProjetMapper::toResponse);
    }

    private Promotion findPromotion(Long id) {
        return promotionRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Promotion introuvable avec l'identifiant : " + id
                ));
    }

    private Competence findCompetence(Long id) {
        return competenceRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Compétence introuvable avec l'identifiant : " + id
                ));
    }
}
