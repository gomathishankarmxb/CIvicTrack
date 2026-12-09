package com.civictrack.repository;

import com.civictrack.domain.AppUser;
import com.civictrack.domain.Asset;
import com.civictrack.domain.AssetCategory;
import com.civictrack.domain.Complaint;
import com.civictrack.domain.ComplaintSeverity;
import com.civictrack.domain.ComplaintStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface ComplaintRepository extends JpaRepository<Complaint, Long> {
    Optional<Complaint> findByComplaintCodeIgnoreCase(String complaintCode);
    Optional<Complaint> findByPhotoFileName(String photoFileName);
    List<Complaint> findByReporterOrderByCreatedAtDesc(AppUser reporter);
    long countByAsset(Asset asset);
    long countByAssetAndStatusIn(Asset asset, List<ComplaintStatus> statuses);
    Page<Complaint> findByReporterOrderByCreatedAtDesc(AppUser reporter, Pageable pageable);
    long countByStatus(ComplaintStatus status);
    long countBySeverityAndStatusNot(ComplaintSeverity severity, ComplaintStatus status);
    List<Complaint> findTop8ByOrderByCreatedAtDesc();
    List<Complaint> findTop8BySeverityAndStatusNotOrderByCreatedAtDesc(ComplaintSeverity severity, ComplaintStatus status);

    @Query("select c from Complaint c " +
           "where (:status is null or c.status = :status) and (:severity is null or c.severity = :severity) and " +
           "(:category is null or c.category = :category) and (:workerId is null or exists " +
           "(select w.id from WorkOrder w where w.complaint = c and w.worker.id = :workerId)) and " +
           "(:from is null or c.createdAt >= :from) and (:to is null or c.createdAt < :to) and " +
           "(:location is null or lower(c.location) like lower(concat('%', :location, '%'))) ")
    Page<Complaint> search(@Param("status") ComplaintStatus status, @Param("severity") ComplaintSeverity severity,
                           @Param("category") AssetCategory category, @Param("workerId") Long workerId,
                           @Param("from") LocalDateTime from, @Param("to") LocalDateTime to,
                           @Param("location") String location, Pageable pageable);

    @Query("select c.category, count(c) from Complaint c group by c.category")
    List<Object[]> countByCategory();
    @Query("select c.status, count(c) from Complaint c group by c.status")
    List<Object[]> countByStatus();
    @Query("select count(c) from Complaint c where c.severity = com.civictrack.domain.ComplaintSeverity.CRITICAL " +
           "and c.status not in (com.civictrack.domain.ComplaintStatus.CLOSED, com.civictrack.domain.ComplaintStatus.REJECTED)")
    long countCriticalOpen();
    @Query("select c from Complaint c where c.severity = com.civictrack.domain.ComplaintSeverity.CRITICAL " +
           "and c.status not in (com.civictrack.domain.ComplaintStatus.CLOSED, com.civictrack.domain.ComplaintStatus.REJECTED) order by c.createdAt desc")
    List<Complaint> findCriticalOpen(org.springframework.data.domain.Pageable pageable);
    @Query("select function('date_format', c.createdAt, '%Y-%m'), count(c) from Complaint c " +
           "where c.createdAt >= :since group by function('date_format', c.createdAt, '%Y-%m') order by 1")
    List<Object[]> countByMonthSince(@Param("since") LocalDateTime since);
}
