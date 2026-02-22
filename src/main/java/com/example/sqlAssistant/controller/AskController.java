package com.example.sqlAssistant.controller;

import com.example.sqlAssistant.model.QueryResult;
import com.example.sqlAssistant.service.SqlQueryService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
public class AskController {

    private static final Logger logger = LoggerFactory.getLogger(AskController.class);
    private final SqlQueryService sqlQueryService;

    public AskController(SqlQueryService sqlQueryService) {
        this.sqlQueryService = sqlQueryService;
    }

    @GetMapping("/")
    public String index() {
        logger.debug("Accessing index page");
        return "index";
    }

    @PostMapping("/ask")
    public String ask(@RequestParam String question, Model model) {
        logger.info("Received question: {}", question);
        model.addAttribute("question", question);

        try {
            QueryResult result = sqlQueryService.processQuestion(question);

            model.addAttribute("sql", result.sql());
            model.addAttribute("executionTime", result.executionTimeMs());

            if (result.hasResults()) {
                model.addAttribute("headers", result.headers());
                model.addAttribute("rows", result.rows());
            } else {
                model.addAttribute("error", "No results found.");
            }

        } catch (Exception e) {
            logger.error("Error processing question", e);
            model.addAttribute("error", e.getMessage());
        }

        return "index";
    }
}
