package com.civictrack.web;

import com.civictrack.service.AssetService;
import com.google.zxing.BarcodeFormat;
import com.google.zxing.EncodeHintType;
import com.google.zxing.qrcode.QRCodeWriter;
import com.google.zxing.client.j2se.MatrixToImageWriter;
import org.springframework.http.CacheControl;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.io.ByteArrayOutputStream;
import java.util.Map;

@Controller
public class QrCodeController {
    private final AssetService assets;
    public QrCodeController(AssetService assets) { this.assets = assets; }
    @GetMapping("/admin/assets/{id}/qr.png") @ResponseBody
    public ResponseEntity<byte[]> download(@PathVariable long id) throws Exception {
        var asset = assets.requireById(id);
        String target = ServletUriComponentsBuilder.fromCurrentContextPath().path("/assets/{code}")
                .buildAndExpand(asset.getAssetCode()).toUriString();
        var hints = Map.<EncodeHintType, Object>of(EncodeHintType.MARGIN, 2, EncodeHintType.CHARACTER_SET, "UTF-8");
        var matrix = new QRCodeWriter().encode(target, BarcodeFormat.QR_CODE, 440, 440, hints);
        ByteArrayOutputStream output = new ByteArrayOutputStream();
        MatrixToImageWriter.writeToStream(matrix, "PNG", output);
        return ResponseEntity.ok().contentType(MediaType.IMAGE_PNG).cacheControl(CacheControl.noCache())
                .header("Content-Disposition", "attachment; filename=\"" + asset.getAssetCode() + "-qr.png\"")
                .body(output.toByteArray());
    }
}
