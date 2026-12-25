package com.vehicle.servicecenter.controller;

import jakarta.servlet.RequestDispatcher;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.boot.web.servlet.error.ErrorController;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
public class CustomErrorController implements ErrorController {

    @RequestMapping("/error")
    public String handleError(HttpServletRequest request, Model model) {
        Object status = request.getAttribute(RequestDispatcher.ERROR_STATUS_CODE);
        int statusCode = status != null ? Integer.parseInt(status.toString()) : 500;
        model.addAttribute("statusCode", statusCode);
        if (statusCode == 404) {
            return "error/404";
        }
        if (statusCode == 403) {
            return "error/403";
        }
        model.addAttribute("errorTitle", "Error " + statusCode);
        model.addAttribute("errorMessage", "An error occurred while processing your request.");
        return "error/error";
    }
}
