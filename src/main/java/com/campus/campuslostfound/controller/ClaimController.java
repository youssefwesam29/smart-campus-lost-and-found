package com.campus.campuslostfound.controller;

import com.campus.campuslostfound.model.Item;
import com.campus.campuslostfound.model.User;
import com.campus.campuslostfound.service.ClaimService;
import com.campus.campuslostfound.service.ItemService;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.Optional;

@Controller
@RequestMapping("/claims")
public class ClaimController {

    @Autowired
    private ClaimService claimService;

    @Autowired
    private ItemService itemService;

    @PostMapping
    public String submitClaim(@RequestParam("itemId") Long itemId,
                              @RequestParam("proofDescription") String proofDescription,
                              HttpSession session,
                              RedirectAttributes redirectAttributes) {
        
        User loggedInUser = (User) session.getAttribute("loggedInUser");
        if (loggedInUser == null) {
            return "redirect:/login";
        }

        Optional<Item> itemOpt = itemService.getItemById(itemId);
        if (itemOpt.isPresent()) {
            Item item = itemOpt.get();
            boolean created = claimService.submitClaim(item, loggedInUser, proofDescription);
            if (created) {
                redirectAttributes.addFlashAttribute("successMessage", 
                    "Submitted! Your notice/claim for '" + item.getTitle() + "' is now awaiting Admin review.");
            } else {
                redirectAttributes.addFlashAttribute("infoMessage", 
                    "You have already submitted a request for '" + item.getTitle() + "'.");
            }
        }

        return "redirect:/items";
    }
}