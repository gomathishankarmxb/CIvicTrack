package com.civictrack.web;

import com.civictrack.domain.AssetCategory;
import com.civictrack.domain.AssetCondition;
import com.civictrack.domain.AppUser;
import com.civictrack.service.AssetService;
import com.civictrack.service.CurrentUserService;
import com.civictrack.web.form.AssetForm;
import jakarta.validation.Valid;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class AssetController {
    private final AssetService assets;
    private final CurrentUserService currentUser;

    public AssetController(AssetService assets, CurrentUserService currentUser) {
        this.assets = assets;
        this.currentUser = currentUser;
    }

    @GetMapping("/assets")
    public String publicAssets(@RequestParam(required = false) String q,
                               @RequestParam(required = false) AssetCategory category,
                               @RequestParam(required = false) AssetCondition condition,
                               @RequestParam(required = false) String location,
                               @RequestParam(defaultValue = "0") int page, Model model) {
        model.addAttribute("assetsPage", assets.search(q, category, condition, location, page, 12, "name"));
        model.addAttribute("q", q);
        model.addAttribute("selectedCategory", category);
        model.addAttribute("selectedCondition", condition);
        model.addAttribute("locationQuery", location);
        return "assets/public-list";
    }

    @GetMapping("/assets/{assetCode}")
    public String publicDetails(@PathVariable String assetCode, Model model) {
        var asset = assets.requireByCode(assetCode);
        model.addAttribute("asset", asset);
        model.addAttribute("history", assets.history(asset.getId()));
        model.addAttribute("maintenanceCount", assets.maintenanceCount(asset.getId()));
        return "assets/detail";
    }

    @GetMapping("/admin/assets")
    public String adminAssets(@RequestParam(required = false) String q,
                              @RequestParam(required = false) AssetCategory category,
                              @RequestParam(required = false) AssetCondition condition,
                              @RequestParam(required = false) String location,
                              @RequestParam(defaultValue = "0") int page,
                              @RequestParam(defaultValue = "name") String sort,
                              @RequestParam(defaultValue = "false") boolean archived, Model model) {
        model.addAttribute("assetsPage", assets.searchAdmin(archived, q, category, condition, location, page, 15, sort));
        model.addAttribute("q", q);
        model.addAttribute("selectedCategory", category);
        model.addAttribute("selectedCondition", condition);
        model.addAttribute("locationQuery", location);
        model.addAttribute("sort", sort);
        model.addAttribute("archived", archived);
        return "assets/admin-list";
    }

    @GetMapping("/admin/assets/{id}/archived")
    public String archivedDetails(@PathVariable long id, Model model) {
        var asset = assets.requireByIdIncludingArchived(id);
        if (!asset.isArchived()) return "redirect:/assets/" + asset.getAssetCode();
        model.addAttribute("asset", asset);
        model.addAttribute("history", assets.historyIncludingArchived(id));
        model.addAttribute("maintenanceCount", assets.maintenanceCountIncludingArchived(id));
        return "assets/archived-detail";
    }

    @GetMapping("/admin/assets/new")
    public String newAsset(Model model) {
        model.addAttribute("form", new AssetForm("", AssetCategory.ROAD, "", "", null, null, null, AssetCondition.OPERATIONAL));
        model.addAttribute("editing", false);
        return "assets/form";
    }

    @PostMapping("/admin/assets")
    public String create(@Valid @ModelAttribute("form") AssetForm form, BindingResult result,
                         @RequestParam(required = false) MultipartFile photo,
                         Authentication authentication, Model model, RedirectAttributes flash) {
        if (result.hasErrors()) { model.addAttribute("editing", false); return "assets/form"; }
        var saved = assets.create(form, currentUser.require(authentication), photo);
        flash.addFlashAttribute("successMessage", "Asset " + saved.getAssetCode() + " was registered.");
        return "redirect:/assets/" + saved.getAssetCode();
    }

    @GetMapping("/admin/assets/{id}/edit")
    public String edit(@PathVariable long id, Model model) {
        var asset = assets.requireById(id);
        model.addAttribute("asset", asset);
        model.addAttribute("form", new AssetForm(asset.getName(), asset.getCategory(), asset.getDescription(), asset.getLocation(),
                asset.getLatitude(), asset.getLongitude(), asset.getInstallationDate(), asset.getCondition()));
        model.addAttribute("editing", true);
        return "assets/form";
    }

    @PostMapping("/admin/assets/{id}")
    public String update(@PathVariable long id, @Valid @ModelAttribute("form") AssetForm form, BindingResult result,
                         @RequestParam(required = false) MultipartFile photo, Model model, RedirectAttributes flash) {
        if (result.hasErrors()) { model.addAttribute("editing", true); model.addAttribute("asset", assets.requireById(id)); return "assets/form"; }
        var saved = assets.update(id, form, photo);
        flash.addFlashAttribute("successMessage", "Asset details were updated.");
        return "redirect:/assets/" + saved.getAssetCode();
    }

    @PostMapping("/admin/assets/{id}/archive")
    public String archive(@PathVariable long id, RedirectAttributes flash) {
        assets.archive(id);
        flash.addFlashAttribute("successMessage", "Asset archived. Its maintenance history remains available.");
        return "redirect:/admin/assets";
    }

    @PostMapping("/admin/assets/{id}/restore")
    public String restore(@PathVariable long id, RedirectAttributes flash) {
        assets.restore(id);
        flash.addFlashAttribute("successMessage", "Asset restored to the active inventory.");
        return "redirect:/admin/assets";
    }
}
