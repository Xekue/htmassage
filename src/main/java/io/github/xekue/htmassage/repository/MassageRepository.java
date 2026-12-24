package io.github.xekue.htmassage.repository;

import io.github.xekue.htmassage.model.Massage;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

/**
 * Step 6b: database access for massages.
 * JpaRepository already gives us save, findAll, findById, count, delete ...
 */
public interface MassageRepository extends JpaRepository<Massage, Long> {

    /**
     * Spring Data builds the SQL from the method name:
     * "find all where active = true, ordered by sortOrder ascending".
     *
     * @EntityGraph loads the options in the SAME query (a JOIN).
     * Without it, Hibernate would run one extra query per massage to get its
     * options - the famous "N+1 queries" problem.
     */
    @EntityGraph(attributePaths = "options")
    List<Massage> findAllByActiveTrueOrderBySortOrderAsc();

    /** Step 6c: used by the data seeder to find a massage by its short id */
    Optional<Massage> findBySlug(String slug);
}
