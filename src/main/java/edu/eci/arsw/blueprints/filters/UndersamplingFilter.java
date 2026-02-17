package edu.eci.arsw.blueprints.filters;

import edu.eci.arsw.blueprints.model.Blueprint;
import edu.eci.arsw.blueprints.model.Point;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.annotation.Primary;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

/**
 * UndersamplingFilter: Keeps 1 out of every 2 points (even indices), reducing density.
 * 
 * Example:
 *   Input:  [(0,0), (1,1), (2,2), (3,3), (4,4)]
 *   Output: [(0,0), (2,2), (4,4)]
 * 
 * Activate with profile: spring.profiles.active=undersampling
 */
@Component
@Profile("undersampling")
@Primary
public class UndersamplingFilter implements BlueprintsFilter {
    
    private static final Logger logger = LoggerFactory.getLogger(UndersamplingFilter.class);
    
    @Override
    public Blueprint apply(Blueprint bp) {
        List<Point> in = bp.getPoints();
        
        if (in.size() <= 2) {
            logger.debug("UndersamplingFilter: Blueprint {}/{} has {} points, no filtering needed",
                         bp.getAuthor(), bp.getName(), in.size());
            return bp;
        }
        
        List<Point> out = new ArrayList<>();
        for (int i = 0; i < in.size(); i++) {
            if (i % 2 == 0) {
                out.add(in.get(i));
            }
        }
        
        logger.info("UndersamplingFilter applied to {}/{}: reduced from {} to {} points",
                    bp.getAuthor(), bp.getName(), in.size(), out.size());
        
        return new Blueprint(bp.getAuthor(), bp.getName(), out);
    }
}
