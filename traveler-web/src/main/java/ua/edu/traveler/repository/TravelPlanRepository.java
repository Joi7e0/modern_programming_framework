package ua.edu.traveler.repository;

import jakarta.persistence.LockModeType;
import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import ua.edu.traveler.domain.TravelPlan;

public interface TravelPlanRepository extends JpaRepository<TravelPlan, UUID>, JpaSpecificationExecutor<TravelPlan> {

    @Override
    @EntityGraph(attributePaths = "owner")
    Page<TravelPlan> findAll(Specification<TravelPlan> spec, Pageable pageable);

    @EntityGraph(attributePaths = "owner")
    Optional<TravelPlan> findWithOwnerById(UUID id);

    /** SELECT ... FOR UPDATE: зміни складу й порядку маршруту одного плану виконуються по черзі. */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select p from TravelPlan p where p.id = :id")
    Optional<TravelPlan> lockById(UUID id);

    long countByPublicPlanTrue();

    @Query("""
            select p.currency as currency, count(p) as plans, avg(p.budget) as averageBudget
            from TravelPlan p
            where p.budget is not null
            group by p.currency
            order by count(p) desc, p.currency
            """)
    List<CurrencyStat> budgetsByCurrency();

    interface CurrencyStat {
        String getCurrency();
        long getPlans();
        BigDecimal getAverageBudget();
    }
}
