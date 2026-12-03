package com.example.lab6.controller;

import com.example.lab6.model.Poll;
import com.example.lab6.service.PollService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class PollController {

    private final PollService pollService;

    public PollController(PollService pollService) {
        this.pollService = pollService;
    }

    @GetMapping("/")
    public String index(Model model) {
        model.addAttribute("polls", pollService.getAllPolls());
        return "index";
    }

    @PostMapping("/polls")
    public String createPoll(@RequestParam String title,
                             @RequestParam String ownerName,
                             @RequestParam String candidates) {
        Poll created = pollService.createPoll(title, ownerName, candidates);
        return "redirect:/polls/" + created.getId();
    }

    @GetMapping("/polls/{id}")
    public String viewPoll(@PathVariable Long id, Model model) {
        Poll poll = pollService.getPoll(id);
        model.addAttribute("poll", poll);
        model.addAttribute("voteUrl", pollService.getVoteUrl(id));
        model.addAttribute("resultsUrl", pollService.getResultsUrl(id));
        return "poll";
    }

    @PostMapping("/polls/{id}/vote")
    public String castVote(@PathVariable Long id,
                           @RequestParam(required = false) Long candidateId,
                           @RequestParam String voterName,
                           RedirectAttributes redirectAttributes) {
        if (candidateId == null) {
            redirectAttributes.addFlashAttribute("message", "Оберіть претендента!");
            return "redirect:/polls/" + id;
        }
        String result = pollService.vote(id, candidateId, voterName);
        redirectAttributes.addFlashAttribute("message", result);
        return "redirect:/polls/" + id;
    }

    @PostMapping("/polls/{id}/toggle")
    public String togglePoll(@PathVariable Long id) {
        pollService.togglePollStatus(id);
        return "redirect:/polls/" + id;
    }

    @GetMapping("/polls/{id}/results")
    public String viewResults(@PathVariable Long id, Model model) {
        model.addAttribute("poll", pollService.getPoll(id));
        return "results";
    }
}