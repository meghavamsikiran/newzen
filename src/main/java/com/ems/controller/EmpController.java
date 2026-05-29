package com.ems.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.ems.entity.Employee;
import com.ems.service.EmpService;

import jakarta.servlet.http.HttpSession;

@Controller
public class EmpController {
	
	@Autowired
	private EmpService service;

	@GetMapping("/employees")
	public String home(Model m) {
	    List<Employee> emp = service.getAllEmp();
	    m.addAttribute("employees", emp);
	    return "employees";
	}

	@GetMapping("/addemp")
	public String addEmpForm() {
		return "addemp";
	}
	
	@PostMapping("/empregister")
	public String empRegister(@ModelAttribute Employee e, RedirectAttributes redirectAttrs) {
		if (e.getSalary() < 0) {
			redirectAttrs.addFlashAttribute("error", "Salary cannot be negative.");
			return "redirect:/addemp";
		}
		if (e.getSlab() <= 0) {
			redirectAttrs.addFlashAttribute("error", "Working slab must be greater than 0.");
			return "redirect:/addemp";
		}
		service.addEmp(e);
		redirectAttrs.addFlashAttribute("success", "Employee added successfully.");
		return "redirect:/employees";
	}
	
	@GetMapping("/editemployee/{id}")
	public String editEmp(@PathVariable int id, Model m) {
		Employee e = service.getEmpById(id);
		m.addAttribute("emp", e);
		return "editemployee";
	}
	
	@PostMapping("/updateemployee")
	public String updateEmp(@ModelAttribute Employee e, RedirectAttributes redirectAttrs) {
		if (e.getSalary() < 0) {
			redirectAttrs.addFlashAttribute("error", "Salary cannot be negative.");
			return "redirect:/editemployee/" + e.getId();
		}
		if (e.getSlab() <= 0) {
			redirectAttrs.addFlashAttribute("error", "Working slab must be greater than 0.");
			return "redirect:/editemployee/" + e.getId();
		}
		service.updateEmp(e);
		redirectAttrs.addFlashAttribute("success", "Employee updated successfully.");
		return "redirect:/employees";
	}
	
	@PostMapping("/deleteemployee/{id}")
	public String deleteEmp(@PathVariable int id, RedirectAttributes redirectAttrs) {
		try {
			service.deleteEmp(id);
			redirectAttrs.addFlashAttribute("success", "Employee deleted successfully");
		} catch (Exception e) {
			redirectAttrs.addFlashAttribute("error", "Cannot delete employee: " + e.getMessage());
		}
		return "redirect:/employees";
	}
}
