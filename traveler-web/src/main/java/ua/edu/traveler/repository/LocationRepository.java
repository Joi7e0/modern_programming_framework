package ua.edu.traveler.repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.domain.Limit;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import ua.edu.traveler.domain.Location;

public interface LocationRepository extends JpaRepository<Location, UUID> {

    List<Location> findByPlanIdOrderByVisitOrder(UUID planId);

    Optional<Location> findByIdAndPlanId(UUID id, UUID planId);

    @Query("select coalesce(max(l.visitOrder), 0) from Location l where l.plan.id = :planId")
    int maxOrder(UUID planId);

    /**
     * Міняє місцями дві сусідні точки одним UPDATE: обмеження unique_plan_order (DEFERRABLE)
     * перевіряється після всієї команди, тому проміжного дубліката немає.
     */
    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Query("""
            update Location l
            set l.visitOrder = case when l.visitOrder = :first then :second else :first end
            where l.plan.id = :planId and l.visitOrder in (:first, :second)
            """)
    int swapOrder(UUID planId, int first, int second);

    /** Закриває пропуск у нумерації після видалення точки. */
    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Query("update Location l set l.visitOrder = l.visitOrder - 1 where l.plan.id = :planId and l.visitOrder > :removed")
    int closeGap(UUID planId, int removed);

    @Query("""
            select min(l.name) as name, count(distinct l.plan.id) as plans
            from Location l
            where l.plan.publicPlan = true
            group by lower(trim(l.name))
            order by count(distinct l.plan.id) desc, min(l.name)
            """)
    List<PopularLocation> popularInPublicPlans(Limit limit);

    interface PopularLocation {
        String getName();
        long getPlans();
    }
}
