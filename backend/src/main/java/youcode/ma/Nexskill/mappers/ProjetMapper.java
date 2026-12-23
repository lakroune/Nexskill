package youcode.ma.Nexskill.mappers;

import java.util.List;

import youcode.ma.Nexskill.dto.requests.ProjetRequest;
import youcode.ma.Nexskill.dto.responses.ProjetResponse;
import youcode.ma.Nexskill.entities.CahierDesCharges;
import youcode.ma.Nexskill.entities.Competence;
import youcode.ma.Nexskill.entities.Formateur;
import youcode.ma.Nexskill.entities.Promotion;
import youcode.ma.Nexskill.entities.Projet;

public final class ProjetMapper {

    private ProjetMapper() {
    }

    public static Projet toEntity(
            ProjetRequest request,
            Formateur formateur,
            CahierDesCharges cahierDesCharges,
            List<Promotion> promotions,
            List<Competence> competences
    ) {
        if (request == null) {
            return null;
        }
        Projet projet = new Projet(
                request.getTitre(),
                request.getDescription(),
                request.getDateDebut(),
                request.getDateLimite(),
                request.getStatut()
        );
        projet.setFormateur(formateur);
        projet.setCahierDesCharges(cahierDesCharges);
        if (cahierDesCharges != null) {
            cahierDesCharges.setProjet(projet);
        }
        projet.setPromotions(promotions);
        projet.setCompetences(competences);
        return projet;
    }

    public static ProjetResponse toResponse(Projet projet) {
        if (projet == null) {
            return null;
        }
        return new ProjetResponse(
                projet.getId(),
                projet.getTitre(),
                projet.getDescription(),
                projet.getDateCreation(),
                projet.getDateDebut(),
                projet.getDateLimite(),
                projet.getStatut(),
                projet.getFormateur() == null ? null : projet.getFormateur().getId(),
                projet.getCahierDesCharges() == null ? null : projet.getCahierDesCharges().getId(),
                projet.getLivrables().stream().map(livrable -> livrable.getId()).toList(),
                projet.getPromotions().stream().map(promotion -> promotion.getId()).toList(),
                projet.getCompetences().stream().map(competence -> competence.getId()).toList()
        );
    }
}
