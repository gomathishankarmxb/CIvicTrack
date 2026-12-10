package com.civictrack.service;

import com.civictrack.domain.*;
import com.civictrack.exception.InvalidWorkflowException;
import com.civictrack.exception.NotFoundException;
import com.civictrack.repository.AssetRepository;
import com.civictrack.repository.ComplaintRepository;
import com.civictrack.web.form.ComplaintForm;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ComplaintServiceTest {
    @Mock ComplaintRepository complaints;
    @Mock AssetRepository assets;
    @Mock FileStorageService storage;

    @Test
    void citizenSubmissionCreatesAReferenceAndInitialStatusHistory() {
        AppUser reporter = org.mockito.Mockito.mock(AppUser.class);
        when(complaints.findByComplaintCodeIgnoreCase(org.mockito.ArgumentMatchers.anyString())).thenReturn(Optional.empty());
        when(complaints.save(org.mockito.ArgumentMatchers.any(Complaint.class))).thenAnswer(invocation -> invocation.getArgument(0));
        ComplaintService service = new ComplaintService(complaints, assets, storage);
        ComplaintForm form = new ComplaintForm("", AssetCategory.ROAD, "A sample road issue needs inspection.",
                ComplaintSeverity.MEDIUM, "Sample Ward 2", null, null);

        Complaint saved = service.submit(form, reporter, null);

        assertTrue(saved.getComplaintCode().startsWith("CMP-"));
        assertEquals(ComplaintStatus.REPORTED, saved.getStatus());
        assertEquals(1, saved.getHistory().size());
        assertEquals(ComplaintStatus.REPORTED, saved.getHistory().getFirst().getNewStatus());
    }

    @Test
    void administratorCanVerifyAReportedComplaintAndHistoryIsRecorded() {
        Complaint complaint = new Complaint();
        complaint.setStatus(ComplaintStatus.REPORTED);
        AppUser admin = org.mockito.Mockito.mock(AppUser.class);
        when(complaints.findById(7L)).thenReturn(Optional.of(complaint));
        ComplaintService service = new ComplaintService(complaints, assets, storage);

        service.verify(7L, admin);

        assertEquals(ComplaintStatus.VERIFIED, complaint.getStatus());
        assertEquals(1, complaint.getHistory().size());
        assertEquals(ComplaintStatus.VERIFIED, complaint.getHistory().getFirst().getNewStatus());
    }

    @Test
    void verificationRejectsAComplaintThatHasAlreadyBeenAssigned() {
        Complaint complaint = new Complaint();
        complaint.setStatus(ComplaintStatus.ASSIGNED);
        when(complaints.findById(3L)).thenReturn(Optional.of(complaint));
        ComplaintService service = new ComplaintService(complaints, assets, storage);

        assertThrows(InvalidWorkflowException.class, () -> service.verify(3L, org.mockito.Mockito.mock(AppUser.class)));
        assertEquals(ComplaintStatus.ASSIGNED, complaint.getStatus());
        assertTrue(complaint.getHistory().isEmpty());
    }

    @Test
    void administratorClosureMovesResolvedComplaintToClosedAndRecordsHistory() {
        Complaint complaint = new Complaint();
        complaint.setStatus(ComplaintStatus.RESOLVED);
        AppUser admin = org.mockito.Mockito.mock(AppUser.class);
        ComplaintService service = new ComplaintService(complaints, assets, storage);

        service.closeResolved(complaint, admin);

        assertEquals(ComplaintStatus.CLOSED, complaint.getStatus());
        assertEquals(ComplaintStatus.RESOLVED, complaint.getHistory().getFirst().getPreviousStatus());
        assertEquals(ComplaintStatus.CLOSED, complaint.getHistory().getFirst().getNewStatus());
    }

    @Test
    void citizenCannotReadAnotherAccountComplaint() {
        AppUser reporter = org.mockito.Mockito.mock(AppUser.class);
        AppUser otherCitizen = org.mockito.Mockito.mock(AppUser.class);
        when(reporter.getId()).thenReturn(5L);
        when(otherCitizen.getId()).thenReturn(9L);
        Complaint complaint = new Complaint();
        complaint.setComplaintCode("CMP-ONE");
        complaint.setReporter(reporter);
        when(complaints.findByComplaintCodeIgnoreCase("CMP-ONE")).thenReturn(Optional.of(complaint));
        ComplaintService service = new ComplaintService(complaints, assets, storage);

        assertThrows(NotFoundException.class, () -> service.requireForCitizen("CMP-ONE", otherCitizen));
    }

    @Test
    void complaintCoordinatesMustBeEnteredAsAPair() {
        ComplaintService service = new ComplaintService(complaints, assets, storage);
        ComplaintForm form = new ComplaintForm("", AssetCategory.ROAD, "A road surface needs a closer inspection.",
                ComplaintSeverity.MEDIUM, "Sample Ward 1", 12.91, null);

        assertThrows(InvalidWorkflowException.class, () -> service.submit(form,
                org.mockito.Mockito.mock(AppUser.class), null));
    }

    @Test
    void complaintCannotUseADecommissionedAsset() {
        Asset asset = new Asset();
        asset.setCondition(AssetCondition.DECOMMISSIONED);
        when(assets.findByAssetCodeIgnoreCaseAndArchivedFalse("DEMO-AST-001")).thenReturn(Optional.of(asset));
        ComplaintService service = new ComplaintService(complaints, assets, storage);
        ComplaintForm form = new ComplaintForm("DEMO-AST-001", AssetCategory.ROAD, "A road surface needs a closer inspection.",
                ComplaintSeverity.MEDIUM, "Sample Ward 1", null, null);

        assertThrows(InvalidWorkflowException.class, () -> service.submit(form,
                org.mockito.Mockito.mock(AppUser.class), null));
    }

    @Test
    void complaintDescriptionMustRemainLongEnoughAfterTrimming() {
        ComplaintService service = new ComplaintService(complaints, assets, storage);
        ComplaintForm form = new ComplaintForm("", AssetCategory.ROAD, "           a",
                ComplaintSeverity.MEDIUM, "Sample Ward 1", null, null);

        assertThrows(InvalidWorkflowException.class, () -> service.submit(form,
                org.mockito.Mockito.mock(AppUser.class), null));
    }
}
