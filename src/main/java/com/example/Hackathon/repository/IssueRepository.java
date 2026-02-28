package com.example.Hackathon.repository;



import java.time.LocalDateTime;
import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.example.Hackathon.entity.Issue;
import com.example.Hackathon.entity.IssueStatus;
import com.example.Hackathon.entity.User;

@Repository
public interface IssueRepository extends JpaRepository<Issue, Long> {
    Page<Issue> findByCreatedBy(User createdBy, Pageable pageable);
    Page<Issue> findByAssignedTo(User assignedTo, Pageable pageable);
    Page<Issue> findByStatus(IssueStatus status, Pageable pageable);
    Page<Issue> findByStatusAndAssignedTo(IssueStatus status, User assignedTo, Pageable pageable);
    Page<Issue> findByStatusAndCreatedBy(IssueStatus status, User createdBy, Pageable pageable);
    List<Issue> findByDueDateBetween(LocalDateTime start, LocalDateTime end);
    
    @Query("SELECT i FROM Issue i WHERE i.status IN :statuses")
    Page<Issue> findByStatusIn(@Param("statuses") List<IssueStatus> statuses, Pageable pageable);
    
    @Query("SELECT COUNT(i) FROM Issue i WHERE i.status = :status")
    Long countByStatus(@Param("status") IssueStatus status);
    
    @Query("SELECT COUNT(i) FROM Issue i WHERE i.assignedTo = :user")
    Long countByAssignedTo(@Param("user") User user);
    
    @Query("SELECT COUNT(i) FROM Issue i WHERE i.createdBy = :user")
    Long countByCreatedBy(@Param("user") User user);
}