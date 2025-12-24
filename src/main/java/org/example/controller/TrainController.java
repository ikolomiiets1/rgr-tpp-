package org.example.controller;

import lombok.RequiredArgsConstructor;
import org.example.entity.Train;
import org.example.service.TrainService;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Date;
import java.util.List;

@Controller
@RequestMapping("/trains")
@RequiredArgsConstructor
public class TrainController {
    private final TrainService trainService;

    @GetMapping
    @PreAuthorize("hasAnyRole('USER', 'ADMIN')")
    public String getAllTrains(Model model){
        List<Train> trains = trainService.getAllTrains();
        model.addAttribute("trains", trains);
        return "trains/list";
    }

    @GetMapping("/add")
    @PreAuthorize("hasRole('ADMIN')")
    public String showAddForm(Model model){
        model.addAttribute("train", new Train());
        return "trains/add";
    }

    @PostMapping("/add")
    @PreAuthorize("hasRole('ADMIN')")
    public String addTrain(
            @ModelAttribute Train train,
            @RequestParam("departureTime") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime departureTime,
            @RequestParam("arrivalTime") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime arrivalTime,
            RedirectAttributes redirectAttributes){
        train.setDepartureTime(departureTime);
        train.setArrivalTime(arrivalTime);
        trainService.saveTrain(train);
        redirectAttributes.addFlashAttribute("successMessage", "Потяг успішно додано!");
        return "redirect:/trains";
    }

    @GetMapping("/edit/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public String showEditForm(@PathVariable Long id, Model model){
        Train train = trainService.getTrainById(id)
                .orElseThrow(() -> new RuntimeException("Потяг не знайдено"));
        model.addAttribute("train", train);
        return "trains/edit";
    }

    @PostMapping("/edit/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public String updateTrain(
            @PathVariable Long id,
            @ModelAttribute Train train,
            @RequestParam("departureTime") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime departureTime,
            @RequestParam("arrivalTime") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime arrivalTime,
            RedirectAttributes redirectAttributes){
        train.setDepartureTime(departureTime);
        train.setArrivalTime(arrivalTime);
        trainService.updateTrain(id, train);
        redirectAttributes.addFlashAttribute("successMessage", "Потяг успішно оновлено!");
        return "redirect:/trains";
    }

    @PostMapping("/delete/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public String deleteTrain(@PathVariable Long id, RedirectAttributes redirectAttributes){
        trainService.deleteTrain(id);
        redirectAttributes.addFlashAttribute("successMessage", "Потяг успішно видалено!");
        return "redirect:/trains";
    }

}
