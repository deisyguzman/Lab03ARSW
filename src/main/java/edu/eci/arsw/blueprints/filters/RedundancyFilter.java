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
 * RedundancyFilter: Removes consecutive duplicate points to reduce redundancy.
 * 
 * Example:
 *   Input:  [(1,1), (1,1), (2,2), (2,2), (3,3)]
 *   Output: [(1,1), (2,2), (3,3)]
 * 
 * Activate with profile: spring.profiles.active=redundancy
 */
@Component
@Profile("redundancy")
@Primary
public class RedundancyFilter implements BlueprintsFilter {
    
    private static final Logger logger = LoggerFactory.getLogger(RedundancyFilter.class);
    
    @Override
    public Blueprint apply(Blueprint bp) {
        List<Point> in = bp.getPoints();
        if (in.isEmpty()) {
            logger.debug("RedundancyFilter: Blueprint {}/{} has no points", 
                         bp.getAuthor(), bp.getName());
            return bp;
        }
        
        List<Point> out = new ArrayList<>();
        Point prev = null;
        int removedCount = 0;
        
        for (Point p : in) {
            if (prev == null || !(prev.x() == p.x() && prev.y() == p.y())) {
                out.add(p);
                prev = p;
            } else {
                removedCount++;
            }
        }
        
        logger.info("RedundancyFilter applied to {}/{}: {} points removed (from {} to {})",
                    bp.getAuthor(), bp.getName(), removedCount, in.size(), out.size());
        
        return new Blueprint(bp.getAuthor(), bp.getName(), out);
    }
}
