package com.civictrack.web;

import com.civictrack.service.AssetService;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ResponseBody;

import java.time.LocalDate;
import java.util.List;

@Controller
public class MapController {
    private final AssetService assets;
    public MapController(AssetService assets) { this.assets = assets; }
    @GetMapping("/admin/map") public String map() { return "assets/map"; }
    @GetMapping("/api/admin/assets/map") @ResponseBody
    public List<MapAsset> points() {
        return assets.mappedAssets().stream().map(a -> new MapAsset(a.getAssetCode(), a.getName(), a.getCategory().getLabel(),
                a.getLocation(), a.getCondition().name(), a.getLatitude(), a.getLongitude(), a.getLastMaintenanceDate())).toList();
    }
    public record MapAsset(String assetCode, String name, String category, String location, String condition,
                           Double latitude, Double longitude, LocalDate lastMaintenanceDate) { }
}
