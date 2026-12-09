package com.civictrack.service;

import com.civictrack.domain.*;
import com.civictrack.repository.AssetRepository;
import com.civictrack.repository.MaintenanceRecordRepository;
import com.civictrack.web.form.AssetForm;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AssetServiceTest {
    @Mock AssetRepository assets;
    @Mock MaintenanceRecordRepository maintenance;
    @Mock com.civictrack.repository.ComplaintRepository complaints;
    @Mock com.civictrack.repository.WorkOrderRepository workOrders;
    @Mock FileStorageService storage;

    @Test
    void createGeneratesAnAssetCodeAndStoresValidatedDetails() {
        when(assets.existsByAssetCode(anyString())).thenReturn(false);
        when(assets.save(any(Asset.class))).thenAnswer(invocation -> invocation.getArgument(0));
        AssetService service = new AssetService(assets, maintenance, complaints, workOrders, storage);
        AppUser admin = mock(AppUser.class);
        AssetForm form = new AssetForm("Oak Street Light", AssetCategory.STREETLIGHT, "Sample fixture",
                "Demo Ward 2", 12.9, 77.5, null, AssetCondition.OPERATIONAL);

        Asset asset = service.create(form, admin, null);

        assertTrue(asset.getAssetCode().startsWith("AST-"));
        assertEquals("Oak Street Light", asset.getName());
        assertEquals(AssetCondition.OPERATIONAL, asset.getCondition());
        assertEquals(admin, asset.getCreatedBy());
        verify(assets).save(asset);
    }

    @Test
    void archiveHidesAssetWithoutDeletingIt() {
        Asset asset = new Asset();
        when(assets.findById(2L)).thenReturn(java.util.Optional.of(asset));
        AssetService service = new AssetService(assets, maintenance, complaints, workOrders, storage);

        service.archive(2L);

        assertTrue(asset.isArchived());
        verify(assets, never()).delete(any(Asset.class));
    }

    @Test
    void assetWithOpenComplaintCannotBeArchived() {
        Asset asset = new Asset();
        when(assets.findById(2L)).thenReturn(java.util.Optional.of(asset));
        when(complaints.countByAssetAndStatusIn(eq(asset), anyList())).thenReturn(1L);
        AssetService service = new AssetService(assets, maintenance, complaints, workOrders, storage);

        assertThrows(com.civictrack.exception.InvalidWorkflowException.class, () -> service.archive(2L));
        assertFalse(asset.isArchived());
    }

    @Test
    void administratorCanEditAssetDetails() {
        Asset asset = new Asset();
        asset.setName("Old name");
        when(assets.findById(4L)).thenReturn(java.util.Optional.of(asset));
        AssetService service = new AssetService(assets, maintenance, complaints, workOrders, storage);
        AssetForm form = new AssetForm("Updated park light", AssetCategory.STREETLIGHT, "Checked during inspection.",
                "Sample Ward 3", 12.91, 77.51, null, AssetCondition.OPERATIONAL);

        Asset updated = service.update(4L, form, null);

        assertEquals("Updated park light", updated.getName());
        assertEquals("Sample Ward 3", updated.getLocation());
        assertEquals(12.91, updated.getLatitude());
    }
}
