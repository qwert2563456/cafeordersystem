package com.example.cafeordersystem.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import com.example.cafeordersystem.service.UserService;

@Controller
public class HomeController {



	@GetMapping("/")
	public String index(Model model) {
		model.addAttribute("siteName", "My Café Online");
		model.addAttribute("message", "オンラインカフェへようこそ！");
		return "index";
	}

}
