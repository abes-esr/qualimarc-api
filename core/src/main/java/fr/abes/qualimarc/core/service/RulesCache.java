package fr.abes.qualimarc.core.service;

import fr.abes.qualimarc.core.model.entity.qualimarc.rules.ComplexRule;
import fr.abes.qualimarc.core.utils.TypeAnalyse;
import fr.abes.qualimarc.core.utils.TypeThese;
import org.springframework.stereotype.Component;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;

import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

/**
 * Cache en mémoire des règles Qualimarc partagé entre {@link RuleService} et {@link ReferenceService}.
 * Utilise un compteur d'époque pour éviter qu'un chargement en vol ne republie des règles obsolètes après invalidation.
 */
@Component
public class RulesCache {
    public record RulesCacheKey(TypeAnalyse typeAnalyse, Set<String> familleIds, Set<TypeThese> typeThese, Set<Object> ruleSetIds) {}

    private final Map<RulesCacheKey, Set<ComplexRule>> resultRulesCache = new ConcurrentHashMap<>();
    private volatile List<ComplexRule> allComplexRulesCache;
    private final AtomicLong epoch = new AtomicLong(0);

    public long currentEpoch() {
        return epoch.get();
    }

    public Set<ComplexRule> getResultRules(RulesCacheKey key) {
        return resultRulesCache.get(key);
    }

    public synchronized void putResultRulesIfEpochMatches(RulesCacheKey key, Set<ComplexRule> rules, long expectedEpoch) {
        if (epoch.get() == expectedEpoch) {
            resultRulesCache.put(key, rules);
        }
    }

    public List<ComplexRule> getAllComplexRules() {
        return allComplexRulesCache;
    }

    public synchronized void putAllComplexRulesIfEpochMatches(List<ComplexRule> rules, long expectedEpoch) {
        if (epoch.get() == expectedEpoch) {
            this.allComplexRulesCache = rules;
        }
    }

    public void invalidate() {
        clearNow();
        if (TransactionSynchronizationManager.isSynchronizationActive()) {
            TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
                @Override
                public void afterCommit() {
                    clearNow();
                }
            });
        }
    }

    private synchronized void clearNow() {
        epoch.incrementAndGet();
        resultRulesCache.clear();
        allComplexRulesCache = null;
    }
}
