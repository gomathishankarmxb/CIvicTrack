package com.civictrack.service;

import com.civictrack.domain.*;
import com.civictrack.exception.InvalidWorkflowException;
import com.civictrack.exception.NotFoundException;
import com.civictrack.repository.AssetRepository;
import com.civictrack.repository.ComplaintRepository;
import com.civictrack.repository.MaintenanceRecordRepository;
import com.civictrack.repository.WorkOrderRepository;
import com.civictrack.web.form.AssetForm;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.util.Locale;
import java.util.UUID;

@Service
public class AssetService {
    private final AssetRepository assets;
    private final MaintenanceRecordRepository maintenance;
    private final ComplaintRepository complaints;
    private final WorkOrderRepository workOrders;
    private final FileStorageService storage;

    public AssetService(AssetRepository assets, MaintenanceRecordRepository maintenance, ComplaintRepository complaints,
                        WorkOrderRepository workOrders, FileStorageService storage) {
        this.assets = assets;
        this.maintenance = maintenance;
        this.complaints = complaints;
        this.workOrders = workOrders;
        this.storage = storage;
    }

    @Transactional(readOnly = true)
    public Page<Asset> search(String query, AssetCategory category, AssetCondition condition, String location,
                              int page, int size, String sort) {
        String safeSort = switch (sort == null ? "name" : sort) {
            case "condition" -> "condition";
            case "category" -> "category";
            case "assetCode" -> "assetCode";
            default -> "name";
        };
        Pageable pageable = PageRequest.of(Math.max(0, page), Math.min(Math.max(1, size), 50), Sort.by(safeSort));
        return assets.search(blankToNull(query), category, condition, blankToNull(location), pageable);
    }

    @Transactional(readOnly = true)
    public Page<Asset> searchAdmin(boolean archived, String query, AssetCategory category, AssetCondition condition,
                                   String location, int page, int size, String sort) {
        String safeSort = switch (sort == null ? "name" : sort) {
            case "condition" -> "condition";
            case "category" -> "category";
            case "assetCode" -> "assetCode";
            default -> "name";
        };
        Pageable pageable = PageRequest.of(Math.max(0, page), Math.min(Math.max(1, size), 50), Sort.by(safeSort));
        return assets.searchAdmin(archived, blankToNull(query), category, condition, blankToNull(location), pageable);
    }

    @Transactional(readOnly = true)
    public Asset requireById(long id) { return assets.findById(id).filter(a -> !a.isArchived())
            .orElseThrow(() -> new NotFoundException("Infrastructure asset not found.")); }
    @Transactional(readOnly = true)
    public Asset requireByIdIncludingArchived(long id) { return assets.findById(id)
            .orElseThrow(() -> new NotFoundException("Infrastructure asset not found.")); }
    @Transactional(readOnly = true)
    public Asset requireByCode(String code) { return assets.findByAssetCodeIgnoreCaseAndArchivedFalse(code)
            .orElseThrow(() -> new NotFoundException("Infrastructure asset not found.")); }
    @Transactional(readOnly = true)
    public java.util.List<Asset> availableForReporting() {
        return assets.findByArchivedFalseAndConditionNotOrderByNameAsc(AssetCondition.DECOMMISSIONED);
    }
    @Transactional(readOnly = true)
    public java.util.List<Asset> mappedAssets() { return assets.findByArchivedFalseAndLatitudeIsNotNullAndLongitudeIsNotNull(); }

    @Transactional
    public Asset create(AssetForm form, AppUser admin, MultipartFile photo) {
        Asset asset = new Asset();
        asset.setAssetCode(generateCode());
        asset.setCreatedBy(admin);
        apply(asset, form);
        if (photo != null && !photo.isEmpty()) asset.setPhotoFileName(storage.storeImage(photo));
        return assets.save(asset);
    }

    @Transactional
    public Asset update(long id, AssetForm form, MultipartFile photo) {
        Asset asset = requireById(id);
        if (asset.getCondition() != AssetCondition.DECOMMISSIONED && form.condition() == AssetCondition.DECOMMISSIONED)
            ensureNoActiveCases(asset);
        apply(asset, form);
        if (photo != null && !photo.isEmpty()) asset.setPhotoFileName(storage.storeImage(photo));
        return asset;
    }

    @Transactional
    public void archive(long id) {
        Asset asset = requireById(id);
        ensureNoActiveCases(asset);
        asset.setArchived(true);
    }

    @Transactional
    public void restore(long id) {
        Asset asset = requireByIdIncludingArchived(id);
        if (!asset.isArchived()) throw new InvalidWorkflowException("This asset is already active.");
        asset.setArchived(false);
    }

    @Transactional(readOnly = true)
    public java.util.List<MaintenanceRecord> history(long id) {
        return maintenance.findByAssetOrderByMaintenanceDateDesc(requireById(id));
    }
    @Transactional(readOnly = true)
    public java.util.List<MaintenanceRecord> historyIncludingArchived(long id) {
        return maintenance.findByAssetOrderByMaintenanceDateDesc(requireByIdIncludingArchived(id));
    }
    @Transactional(readOnly = true)
    public long maintenanceCount(long id) { return complaints.countByAsset(requireById(id)); }
    @Transactional(readOnly = true)
    public long maintenanceCountIncludingArchived(long id) { return complaints.countByAsset(requireByIdIncludingArchived(id)); }
    @Transactional(readOnly = true)
    public long totalCount() { return assets.countByArchivedFalse(); }
    @Transactional(readOnly = true)
    public long countCondition(AssetCondition condition) { return assets.countByConditionAndArchivedFalse(condition); }

    private void apply(Asset asset, AssetForm form) {
        if ((form.latitude() == null) != (form.longitude() == null))
            throw new InvalidWorkflowException("Enter both latitude and longitude, or leave both blank.");
        asset.setName(form.name().trim());
        asset.setCategory(form.category());
        asset.setDescription(form.description() == null ? null : form.description().trim());
        asset.setLocation(form.location().trim());
        asset.setLatitude(form.latitude());
        asset.setLongitude(form.longitude());
        asset.setInstallationDate(form.installationDate());
        asset.setCondition(form.condition());
    }

    private void ensureNoActiveCases(Asset asset) {
        long openComplaints = complaints.countByAssetAndStatusIn(asset, java.util.List.of(ComplaintStatus.REPORTED,
                ComplaintStatus.UNDER_VERIFICATION, ComplaintStatus.VERIFIED, ComplaintStatus.ASSIGNED,
                ComplaintStatus.IN_PROGRESS, ComplaintStatus.RESOLVED));
        long activeWork = workOrders.countByAssetAndStatusIn(asset, java.util.List.of(WorkOrderStatus.ASSIGNED,
                WorkOrderStatus.ACCEPTED, WorkOrderStatus.IN_PROGRESS));
        if (openComplaints > 0 || activeWork > 0)
            throw new InvalidWorkflowException("Resolve or close linked complaints and active work orders before decommissioning or archiving this asset.");
    }

    private String generateCode() {
        String code;
        do { code = "AST-" + UUID.randomUUID().toString().substring(0, 12).toUpperCase(Locale.ROOT); }
        while (assets.existsByAssetCode(code));
        return code;
    }
    private String blankToNull(String value) { return value == null || value.isBlank() ? null : value.trim(); }
}
