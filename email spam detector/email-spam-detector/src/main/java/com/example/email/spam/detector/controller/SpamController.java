package com.example.email.spam.detector.controller;

import com.example.email.spam.detector.Service.WekaNaiveBayesService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;

@Controller
public class SpamController {
    @Autowired
    private WekaNaiveBayesService wekaNaiveBayesService;
    String result;

    @GetMapping("/")
    public String index() {
        return "index";
    }

    @PostMapping("/upload")
    public String uploadArff(@RequestParam("file") MultipartFile file, Model model) {
        try {
            File tempFile = File.createTempFile("uploaded", ".arff");
            file.transferTo(tempFile);

         result = wekaNaiveBayesService.processArffFile(tempFile);//processArffFile() is the name of a method inside the service class
            model.addAttribute("output", result);
        } catch (Exception e) {
            model.addAttribute("output", "Error: " + e.getMessage());
        }
        return "result";
    }
    @GetMapping("/review")
    public String reviewTrainningResult(Model model){
        model.addAttribute("output",result);
        return "result";
    }
    @GetMapping("/classify")
    public String classify() {
        return "classifyemail";
    }
    @PostMapping("/check")
    public String checkEmail(@RequestParam("email") String emailText, Model model) {
        String prediction = wekaNaiveBayesService.classifyNewEmail(emailText);//classifyNewEmail() it is a meethod insidde the service class to predict spam or ham
        model.addAttribute("prediction",prediction);
        return "emailprediction";
    }


}
