package com.springBoot_ITConference;

import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.ModelAndView;

import exception.CustomGenericException;

@Controller
@RequestMapping("/login")
public class LoginController {
    
    @GetMapping
    public String login(String error, String logout, Model model) {
    	
    	Authentication auth = SecurityContextHolder.getContext().getAuthentication();
    	if (auth != null && auth.isAuthenticated() && !(auth instanceof AnonymousAuthenticationToken))
            return "redirect:/";

        if (error != null) model.addAttribute("error", "login.error");
        if (logout != null) model.addAttribute("msg", "login.logout");
        
        return "login";
    }

    @ExceptionHandler(CustomGenericException.class)
    public ModelAndView handleCustomException(CustomGenericException ex) {
        ModelAndView model = new ModelAndView("error/generic_error");
        model.addObject("errCode", ex.getErrCode());
        model.addObject("errMsg", ex.getErrMsg());
        return model;
    }
}
