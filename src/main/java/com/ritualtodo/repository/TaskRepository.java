package com.ritualtodo.repository;

import com.ritualtodo.entity.Section;
import com.ritualtodo.entity.Task;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface TaskRepository extends JpaRepository<Task, Long> {

    /** All tasks for a user on a given date in a specific section. */
    List<Task> findByUserIdAndSectionAndDate(Long userId, Section section, LocalDate date);

    /** All tasks for a user on a given date (used for dashboard stats). */
    @Query("SELECT t FROM Task t WHERE t.user.id = :userId AND t.date = :date")
    List<Task> findByUserIdAndDate(Long userId, LocalDate date);

    /** Count default tasks for a user (used in tests). */
    long countByUserIdAndIsDefault(Long userId, boolean isDefault);
}
