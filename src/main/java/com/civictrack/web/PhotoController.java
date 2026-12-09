package com.civictrack.web;

import com.civictrack.domain.AppUser;
import com.civictrack.exception.NotFoundException;
import com.civictrack.service.AssetService;
import com.civictrack.service.ComplaintService;
import com.civictrack.service.CurrentUserService;
import com.civictrack.service.FileStorageService;
import com.civictrack.service.WorkOrderService;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.http.CacheControl;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.ResponseBody;

import java.io.IOException;
import java.nio.file.Files;

@Controller
public class PhotoController {
    private final AssetService assets;
    private final ComplaintService complaints;
    private final WorkOrderService orders;
    private final CurrentUserService currentUser;
    private final FileStorageService storage;
    public PhotoController(AssetService assets, ComplaintService complaints, WorkOrderService orders,
                           CurrentUserService currentUser, FileStorageService storage) {
        this.assets = assets;
        this.complaints = complaints;
        this.orders = orders;
        this.currentUser = currentUser;
        this.storage = storage;
    }
    @GetMapping("/asset-images/{id}") @ResponseBody
    public ResponseEntity<ByteArrayResource> asset(@PathVariable long id) throws IOException {
        var asset = assets.requireById(id);
        if (asset.getPhotoFileName() == null) throw new NotFoundException("Image not found.");
        return image(asset.getPhotoFileName());
    }
    @GetMapping("/files/complaints/{name}") @ResponseBody
    public ResponseEntity<ByteArrayResource> complaint(@PathVariable String name, Authentication authentication) throws IOException {
        AppUser user = currentUser.require(authentication);
        if (!complaints.canViewPhoto(name, user, orders)) throw new NotFoundException("Image not found.");
        return image(name);
    }
    private ResponseEntity<ByteArrayResource> image(String name) throws IOException {
        var path = storage.resolve(name);
        if (!Files.exists(path)) throw new NotFoundException("Image not found.");
        String type = name.endsWith(".png") ? "image/png" : "image/jpeg";
        return ResponseEntity.ok().contentType(MediaType.parseMediaType(type)).cacheControl(CacheControl.noCache())
                .body(new ByteArrayResource(Files.readAllBytes(path)));
    }
}
