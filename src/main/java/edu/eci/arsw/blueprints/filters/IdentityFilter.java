package edu.eci.arsw.blueprints.filters;

import edu.eci.arsw.blueprints.model.Blueprint;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Component;

/**
 * Default filter: returns the blueprint unchanged.
 * This is the baseline behavior when no profile is active.
 * Used as fallback when no other filter is configured.
 */
@Component
@ConditionalOnMissingBean(name = {"redundancyFilter", "undersamplingFilter"})
@Primary
public class IdentityFilter implements BlueprintsFilter {
    
    private static final Logger logger = LoggerFactory.getLogger(IdentityFilter.class);
    
    @Override
    public Blueprint apply(Blueprint bp) {
        logger.debug("IdentityFilter: No transformation applied to blueprint {}/{}", 
                     bp.getAuthor(), bp.getName());
        return bp;
    }
}
