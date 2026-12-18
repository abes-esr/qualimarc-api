package fr.abes.qualimarc.core.model.entity.qualimarc.rules;

import fr.abes.qualimarc.core.model.entity.notice.Datafield;
import fr.abes.qualimarc.core.model.entity.notice.NoticeXml;
import fr.abes.qualimarc.core.model.entity.qualimarc.reference.FamilleDocument;
import fr.abes.qualimarc.core.model.entity.qualimarc.reference.RuleSet;
import fr.abes.qualimarc.core.model.entity.qualimarc.rules.dependance.Reciprocite;
import fr.abes.qualimarc.core.utils.BooleanOperateur;
import fr.abes.qualimarc.core.utils.Priority;
import fr.abes.qualimarc.core.utils.TypeNoticeLiee;
import fr.abes.qualimarc.core.utils.TypeThese;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.Fetch;
import org.hibernate.annotations.FetchMode;

import java.io.Serializable;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Règle complexe composée à minima d'une règle simple et de n règles liées
 * dans le cas d'une règle composée uniquement d'une règle simple, n=0
 */
@Getter @Setter
@Entity
@Table(name = "RULE")
public class ComplexRule implements Serializable {
    @Id
    @Column(name = "RULE_ID")
    private Integer id;

    @Column(name = "MESSAGE", length = 2000)
    @NotNull
    private String message;

    @Column(name = "PRIORITY")
    @Enumerated(EnumType.STRING)
    @NotNull
    private Priority priority;

    //liste des types de document concernés par la règle
    @ManyToMany(fetch = FetchType.EAGER)
    @JoinTable(
            name = "RULE_FAMILLEDOCUMENTS",
            joinColumns = @JoinColumn(name = "RULE_ID"),
            inverseJoinColumns = @JoinColumn(name = "FAMILLEDOCUMENT_ID")
    )
    private Set<FamilleDocument> famillesDocuments;

    @ElementCollection(targetClass = TypeThese.class)
    @CollectionTable(name = "RULE_TYPETHESE", joinColumns = @JoinColumn(name = "RULE_ID"))
    @Column(name = "TYPES_THESE")
    @Fetch(FetchMode.JOIN)
    @Enumerated(EnumType.STRING)
    private Set<TypeThese> typesThese;

    //liste des jeux de règles préconçus auxquels appartient la règle
    @ManyToMany
    @JoinTable(
            name = "RULE_RULESET",
            joinColumns = @JoinColumn(name = "RULE_ID"),
            inverseJoinColumns = @JoinColumn(name = "RULESET_ID")
    )
    private Set<RuleSet> ruleSet;

    @OneToOne(cascade = CascadeType.ALL)
    @JoinColumn(name = "ID_FIRST_RULE")
    private SimpleRule firstRule;

    @OneToMany(mappedBy = "complexRule", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.EAGER)
    private List<OtherRule> otherRules;

    private boolean isMemeZone = false;

    @Transient
    private final ThreadLocal<MemeZoneState> memeZoneState = ThreadLocal.withInitial(MemeZoneState::new);

    private static final class MemeZoneState {
        private final List<Datafield> savedZone = new ArrayList<>();
        private boolean initialized = false;
        private BooleanOperateur currentOperateur = BooleanOperateur.ET;
    }

    protected ComplexRule(){}

    public ComplexRule(Integer id, String message, Priority priority, Set<FamilleDocument> famillesDocuments, Set<TypeThese> typesThese, SimpleRule firstRule, List<OtherRule> otherRules) {
        this.id = id;
        this.message = message;
        this.priority = priority;
        this.famillesDocuments = famillesDocuments;
        this.typesThese = typesThese;
        this.ruleSet = new HashSet<>();
        this.firstRule = firstRule;
        this.otherRules = otherRules;
    }

    public ComplexRule(Integer id, String message, Priority priority, SimpleRule firstRule, List<OtherRule> otherRules) {
        this.id = id;
        this.message = message;
        this.priority = priority;
        this.famillesDocuments = new HashSet<>();
        this.typesThese = new HashSet<>();
        this.ruleSet = new HashSet<>();
        this.firstRule = firstRule;
        this.otherRules = otherRules;
    }

    public ComplexRule(Integer id, String message, Priority priority, Set<FamilleDocument> famillesDocuments, Set<TypeThese> typesThese, Set<RuleSet> ruleSet, SimpleRule firstRule) {
        this.id = id;
        this.message = message;
        this.priority = priority;
        this.famillesDocuments = famillesDocuments;
        this.typesThese = typesThese;
        this.ruleSet = ruleSet;
        this.firstRule = firstRule;
        this.otherRules = new LinkedList<>();
    }

    public ComplexRule(Integer id, String message, Priority priority, SimpleRule firstRule) {
        this.id = id;
        this.message = message;
        this.priority = priority;
        this.famillesDocuments = new HashSet<>();
        this.typesThese = new HashSet<>();
        this.ruleSet = new HashSet<>();
        this.firstRule = firstRule;
        this.otherRules = new LinkedList<>();
        this.firstRule.setComplexRule(this);
    }

    /**
     * Crée une règle complexe transitoire pour l'évaluation en mémoire sans muter la référence {@code complexRule} de {@code firstRule}.
     */
    public static ComplexRule forTransientEvaluation(Integer id, String message, Priority priority, SimpleRule firstRule) {
        ComplexRule complexRule = new ComplexRule();
        complexRule.id = id;
        complexRule.message = message;
        complexRule.priority = priority;
        complexRule.famillesDocuments = new HashSet<>();
        complexRule.typesThese = new HashSet<>();
        complexRule.ruleSet = new HashSet<>();
        complexRule.firstRule = firstRule;
        complexRule.otherRules = new LinkedList<>();
        return complexRule;
    }

    public ComplexRule(SimpleRule rule) {
        this.firstRule = rule;
        this.otherRules = new LinkedList<>();
        this.famillesDocuments = new HashSet<>();
        this.ruleSet = new HashSet<>();
    }

    public void addRuleSet(RuleSet ruleSet) {
        this.ruleSet.add(ruleSet);
    }

    public void addTypeDocument(FamilleDocument typeDocument) {
        this.famillesDocuments.add(typeDocument);
    }

    public void addTypeThese(TypeThese typeThese) { this.typesThese.add(typeThese); }

    public void addOtherRule(OtherRule otherRule) {
        this.otherRules.add(otherRule);
    }

    /**
     * Méthode qui créer la savedZone si est ne l'a pas déjà été.
     * Méthode qui fait une intersection entre la liste de dataFields en paramètre de la méthode
     * et les datafields contenus dans savedZone, si la savedZone a déjà été créée
     * @param datafields liste de datafields à collecter
     */
    public void setSavedZone(List<Datafield> datafields) {
        MemeZoneState state = this.memeZoneState.get();
        if (!state.initialized) {
            state.savedZone.addAll(datafields);
            state.initialized = true;
            return;
        }
        if (state.currentOperateur == BooleanOperateur.OU) {
            for (Datafield df : datafields) {
                if (!state.savedZone.contains(df)) {
                    state.savedZone.add(df);
                }
            }
        } else {
            state.savedZone.retainAll(datafields);
        }
    }

    /**
     * Renvoie true si la savedZone n'est pas vide
     * Renvoie false si la savedZone est vide
     * @return boolean
     */
    public boolean isSavedZoneIsNotEmpty() {
        return !this.memeZoneState.get().savedZone.isEmpty();
    }

    /**
     * Retourne true si toutes les règles qui la composent sont valides
     * @param notices notices au format xml
     * @return boolean
     */
    public boolean isValid(NoticeXml ... notices) {
        this.memeZoneState.remove();
        try {
            switch (notices.length) {
                case 0:
                    return false;
                case 1:
                    NoticeXml notice = Arrays.stream(notices).findFirst().get();
                    return isValidOneNotice(notice);
                default:
                    return isValidTwoNotices(Arrays.stream(notices).findFirst().get(), Arrays.stream(notices).collect(Collectors.toList()).get(1));
            }
        } finally {
            this.memeZoneState.remove();
        }
    }

    private boolean evaluateChild(SimpleRule child, NoticeXml... targetNotices) {
        ComplexRule previous = child.getActiveComplexRule();
        child.setActiveComplexRule(this);
        try {
            return child.isValid(targetNotices);
        } finally {
            child.setActiveComplexRule(previous);
        }
    }

    /**
     * Méthode permettant de vérifier une règle sur 2 notices. On teste les règles composant la règle simple sur la notice jusqu'à ce qu'on rencontre une règle de dépendance,
     * qui indique que toutes les règles suivantes s'appliqueront à la notice liée
     * @param notice notice source sur laquelle porte la notice
     * @param noticeLiee notice liée à la notice
     * @return true si la règle est valide, false sinon
     */
    private boolean isValidTwoNotices(NoticeXml notice, NoticeXml noticeLiee) {
        MemeZoneState state = this.memeZoneState.get();
        boolean isValid = evaluateChild(firstRule, notice);
        boolean isDependencyFound = false;
        for (OtherRule otherRule : otherRules.stream().sorted(Comparator.comparing(OtherRule::getPosition)).collect(Collectors.toList())) {
            if (otherRule instanceof DependencyRule) {
                //dès qu'on trouve une règle de dépendance dans les linked rule, on informe le programme qu'il doit appliquer les règles suivantes sur la notice liée
                isDependencyFound = true;
                continue;
            }
            LinkedRule linkedRule = (LinkedRule) otherRule;
            state.currentOperateur = linkedRule.getOperateur();
            boolean ruleIsValid;
            //dans le cas d'une règle de réciprocité, on utilise les deux notices pour vérifier la validité de la règle
            if (linkedRule.getRule() instanceof Reciprocite) {
                ruleIsValid = evaluateChild(linkedRule.getRule(), notice, noticeLiee);
            } else {
                ruleIsValid = evaluateChild(linkedRule.getRule(), (isDependencyFound) ? noticeLiee : notice);
            }
            switch (linkedRule.getOperateur()) {
                case ET:
                    isValid &= ruleIsValid;
                    break;
                case OU:
                    isValid |= ruleIsValid;
                    break;
                default:
                    throw new IllegalArgumentException("Operateur booléen invalide");
            }
        }
        return isValid;
    }

    /**
     * Vérifie la validité d'une règle complexe sans règle de dépendance, sur une seule notice
     * @param notice la notice sur laquelle appliquer la méthode
     * @return true si la règle est valide, false sinon
     */
    private boolean isValidOneNotice(NoticeXml notice) {
        MemeZoneState state = this.memeZoneState.get();
        boolean isValid = evaluateChild(firstRule, notice);

        for (OtherRule otherRule : otherRules.stream().sorted(Comparator.comparing(OtherRule::getPosition)).collect(Collectors.toList())) {
            LinkedRule linkedRule = (LinkedRule) otherRule;
            state.currentOperateur = linkedRule.getOperateur();
            switch (linkedRule.getOperateur()) {
                case ET:
                    //équivalent à isValid && linkedRule.getRule().isValid(notice)
                    isValid &= evaluateChild(linkedRule.getRule(), notice);
                    break;
                case OU:
                    //équivalent à isValid || linkedRule.getRule().isValid(notice)
                    isValid |= evaluateChild(linkedRule.getRule(), notice);
                    break;
                default:
                    throw new IllegalArgumentException("Operateur booléen invalide");
            }
        }
        return isValid;
    }

    public List<String> getZonesFromChildren() {
        List<String> liste = new ArrayList<>();
        if (this.getFirstRule().affichageEtiquette) {
             liste.addAll(this.getFirstRule().getZones());
        }
        for (OtherRule rule : this.getOtherRules()) {
            if (rule instanceof LinkedRule) {
                LinkedRule linkedRule = (LinkedRule) rule;
                if (linkedRule.isAffichageEtiquette()) {
                    liste.addAll(rule.getZones());
                }
            } else {
                if (rule instanceof DependencyRule && ((DependencyRule) rule).getTypeNoticeLiee().equals(TypeNoticeLiee.AUTORITE))
                    break;
            }
        }
        return liste.stream().distinct().collect(Collectors.toList());
    }

    /**
     * Méthode permettant de récupérer l'instance d'une linked rule composant la règle complexe de type Dependency
     * @return la linkedRule correspondante, null si aucune dependency rule ne compose la complex Rule
     */
    public DependencyRule getDependencyRule() {
        Optional<OtherRule> linkedRule = this.otherRules.stream().filter(lr -> lr instanceof DependencyRule).findAny();
        return (DependencyRule) linkedRule.orElse(null);
    }


    @Override
    public int hashCode() {
        return getClass().hashCode();
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }
        if (!(obj instanceof ComplexRule other)) {
            return false;
        }
        return this.id != null && this.id.equals(other.getId());
    }
}
