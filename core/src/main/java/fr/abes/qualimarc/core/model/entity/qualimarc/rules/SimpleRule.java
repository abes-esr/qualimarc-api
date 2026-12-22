package fr.abes.qualimarc.core.model.entity.qualimarc.rules;

import fr.abes.qualimarc.core.model.entity.notice.NoticeXml;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.List;

/**
 * Une règle simple n'est jamais utilisée seule, il s'agit d'un objet abstrait qui peut prendre plusieurs type (en fonction du type de l'objet enfant)
 * Elle est toujours rattachée à une règle complexe
 */
@Entity
@NoArgsConstructor
@Getter @Setter
@Inheritance(strategy = InheritanceType.JOINED)
@Table(name = "SIMPLE_RULE")
public abstract class SimpleRule {
    @Id
    @Column(name = "ID")
    protected Integer id;
    @Column(name = "ZONE")
    protected String zone;
    @Column(name = "AFFICHAGE_ETIQUETTE")
    protected Boolean affichageEtiquette;
    @OneToOne(mappedBy = "firstRule")
    private ComplexRule complexRule;
    @OneToOne(mappedBy = "rule")
    private LinkedRule linkedRule;

    @Transient
    private final ThreadLocal<ComplexRule> activeComplexRule = new ThreadLocal<>();

    public SimpleRule(Integer id, String zone, Boolean affichageEtiquette) {
        this.id = id;
        this.zone = zone;
        this.affichageEtiquette = affichageEtiquette;
    }

    public SimpleRule(Integer id, String zone, Boolean affichageEtiquette, ComplexRule complexRule) {
        this.id = id;
        this.zone = zone;
        this.affichageEtiquette = affichageEtiquette;
        this.complexRule = complexRule;
    }

    public abstract boolean isValid(NoticeXml ... notices);

    public abstract List<String> getZones();

    public ComplexRule getActiveComplexRule() {
        return this.activeComplexRule.get();
    }

    public void setActiveComplexRule(ComplexRule rule) {
        if (rule == null) {
            this.activeComplexRule.remove();
        } else {
            this.activeComplexRule.set(rule);
        }
    }

    public ComplexRule getComplexRule() {
        ComplexRule active = this.activeComplexRule.get();
        if (active != null) {
            return active;
        }
        if(this.complexRule != null)
            return this.complexRule;
        if(this.linkedRule != null)
            return this.linkedRule.getComplexRule();
        return null;
    }
}
