package com.civictrack.repository;

import com.civictrack.domain.AppUser;
import com.civictrack.domain.WorkOrder;
import com.civictrack.domain.WorkOrderStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Optional;

public interface WorkOrderRepository extends JpaRepository<WorkOrder, Long> {
    List<WorkOrder> findByWorkerOrderByDueDateAscCreatedAtDesc(AppUser worker);
    List<WorkOrder> findByWorkerAndStatusInOrderByDueDateAsc(AppUser worker, List<WorkOrderStatus> statuses);
    Optional<WorkOrder> findByComplaintId(Long complaintId);
    Optional<WorkOrder> findByWorkOrderCodeIgnoreCase(String workOrderCode);
    long countByAssetAndStatusIn(com.civictrack.domain.Asset asset, List<WorkOrderStatus> statuses);
    long countByStatus(WorkOrderStatus status);
    long countByWorkerAndStatus(AppUser worker, WorkOrderStatus status);
    long countByStatusIn(List<WorkOrderStatus> statuses);
    List<WorkOrder> findByStatusAndMaintenanceRecord_VerifiedFalseOrderByCompletedAtDesc(WorkOrderStatus status);
    List<WorkOrder> findTop5ByStatusAndMaintenanceRecord_VerifiedFalseOrderByCompletedAtDesc(WorkOrderStatus status);
    long countByStatusAndMaintenanceRecord_VerifiedFalse(WorkOrderStatus status);
    List<WorkOrder> findAllByOrderByCreatedAtDesc();
    @Query("select count(w) from WorkOrder w where w.dueDate < current_date and w.status <> com.civictrack.domain.WorkOrderStatus.COMPLETED")
    long countOverdue();
}
