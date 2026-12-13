package com.campus.campuslostfound.controller;

import com.campus.campuslostfound.model.Item;
import com.campus.campuslostfound.model.User;
import com.campus.campuslostfound.service.ClaimService;
import com.campus.campuslostfound.service.ItemService;
import com.campus.campuslostfound.service.ActivityLogService;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.Collections;
import java.util.List;
import java.util.Set;

@Controller
public class ItemController {

    @Autowired
    private ItemService itemService;

    @Autowired
    private ClaimService claimService;

    @Autowired
    private ActivityLogService activityLogService;

    @GetMapping("/items")
    public String showItems(@RequestParam(value = "category", required = false) String category,
                            @CookieValue(value = "preferredCategory", defaultValue = "ALL") String cookieCategory,
                            HttpServletResponse response,
                            Model model,
                            HttpSession session) {

        User loggedInUser = (User) session.getAttribute("loggedInUser");
        if (loggedInUser == null) {
            return "redirect:/login";
        }

        String selectedCategory = (category != null && !category.isEmpty()) ? category : cookieCategory;

        if (category != null && !category.isEmpty()) {
            Cookie preferredCategoryCookie = new Cookie("preferredCategory", category);
            preferredCategoryCookie.setMaxAge(7 * 24 * 60 * 60);
            preferredCategoryCookie.setPath("/");
            response.addCookie(preferredCategoryCookie);
        }

        List<Item> items;
        if (selectedCategory != null && !"ALL".equalsIgnoreCase(selectedCategory)) {
            items = itemService.getItemsByCategory(selectedCategory);
        } else {
            items = itemService.getAllItems();
        }

        Set<Long> claimedItemIds = claimService.getClaimedItemIdsByUser(loggedInUser);

        model.addAttribute("items", items);
        model.addAttribute("selectedCategory", selectedCategory);
        model.addAttribute("currentUser", loggedInUser);
        model.addAttribute("claimedItemIds", claimedItemIds != null ? claimedItemIds : Collections.emptySet());
        return "items";
    }

    @GetMapping("/items/new")
    public String showReportForm(Model model, HttpSession session) {
        if (session.getAttribute("loggedInUser") == null) {
            return "redirect:/login";
        }
        model.addAttribute("item", new Item());
        return "report-item";
    }

    @PostMapping("/items/new")
    public String saveItem(@ModelAttribute("item") Item item, HttpSession session) {
        User loggedInUser = (User) session.getAttribute("loggedInUser");
        if (loggedInUser == null) {
            return "redirect:/login";
        }

        item.setReportedBy(loggedInUser);
        item.setStatus("PENDING");
        itemService.saveItem(item);

        activityLogService.logActivity(
            loggedInUser, 
            "ITEM_CREATED", 
            "Reported item: " + item.getTitle()
        );

        return "redirect:/items";
    }

    @GetMapping("/profile")
    public String showProfile(Model model, HttpSession session) {
        User loggedInUser = (User) session.getAttribute("loggedInUser");
        if (loggedInUser == null) {
            return "redirect:/login";
        }

        model.addAttribute("user", loggedInUser);
        model.addAttribute("claims", claimService.getClaimsByUser(loggedInUser));
        model.addAttribute("logs", activityLogService.getLogsByUser(loggedInUser));
        return "profile";
    }

    @GetMapping("/admin/dashboard")
    public String showAdminDashboard(Model model, HttpSession session) {
        User loggedInUser = (User) session.getAttribute("loggedInUser");
        if (loggedInUser == null || !"ADMIN".equalsIgnoreCase(loggedInUser.getRole())) {
            return "redirect:/login";
        }

        model.addAttribute("claims", claimService.getAllClaims());
        model.addAttribute("logs", activityLogService.getAllLogs());
        return "admin-dashboard";
    }

    @GetMapping("/admin/claims/approve/{id}")
    public String approveClaim(@PathVariable("id") Long claimId, HttpSession session) {
        User loggedInUser = (User) session.getAttribute("loggedInUser");
        if (loggedInUser == null || !"ADMIN".equalsIgnoreCase(loggedInUser.getRole())) {
            return "redirect:/login";
        }

        claimService.updateClaimStatus(claimId, "APPROVED", loggedInUser);
        return "redirect:/admin/dashboard";
    }

    @GetMapping("/admin/claims/reject/{id}")
    public String rejectClaim(@PathVariable("id") Long claimId, HttpSession session) {
        User loggedInUser = (User) session.getAttribute("loggedInUser");
        if (loggedInUser == null || !"ADMIN".equalsIgnoreCase(loggedInUser.getRole())) {
            return "redirect:/login";
        }

        claimService.updateClaimStatus(claimId, "REJECTED", loggedInUser);
        return "redirect:/admin/dashboard";
    }
}