package com.college.blooddonor.controller;

import com.college.blooddonor.model.Donor;
import com.college.blooddonor.repository.DonorRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
public class DonorController {

    @Autowired
    private DonorRepository donorRepository;

    // Called when the "Register as Donor" form is submitted
    @PostMapping("/donors")
    public String registerDonor(@RequestParam String name,
                                 @RequestParam String phone,
                                 @RequestParam String bloodGroup,
                                 @RequestParam String city) {
        Donor donor = new Donor();
        donor.setName(name.trim());
        donor.setPhone(phone.trim());
        donor.setBloodGroup(bloodGroup);
        donor.setCity(city.trim());
        donorRepository.save(donor);

        return "redirect:/?registered=true";
    }
}
