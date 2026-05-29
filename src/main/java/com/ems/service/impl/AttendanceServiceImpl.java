package com.ems.service.impl;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.ems.entity.Attendance;
import com.ems.entity.AttendanceDetails;
import com.ems.repository.AttendanceRepository;
import com.ems.service.AttendanceService;

@Service
public class AttendanceServiceImpl implements AttendanceService {
    @Autowired
    private AttendanceRepository attendanceRepo;

    @Override
    public void markAttendance(Attendance attendance) {
        calculateTotalHoursWorked(attendance);
        attendanceRepo.save(attendance);
    }

    @Override
    public List<Attendance> getAttendanceByDate(LocalDate date) {
        List<Attendance> attendances = attendanceRepo.findByDate(date);
        attendances.forEach(this::calculateTotalHoursWorked);
        return attendances;
    }

    @Override
    public Attendance getAttendanceByDateAndStatuses(LocalDate date, Map<Integer, String> statuses) {
        Attendance attendance = attendanceRepo.findByDateAndStatuses(date, statuses);
        calculateTotalHoursWorked(attendance);
        return attendance;
    }

    @Override
    public List<Attendance> getAllAttendances() {
        List<Attendance> attendances = attendanceRepo.findAll();
        attendances.forEach(this::calculateTotalHoursWorked);
        return attendances;
    }

    @Override
    public List<Attendance> getAttendanceByDateRange(int employeeId, LocalDate startDate, LocalDate endDate) {
        List<Attendance> attendances = attendanceRepo.findByDateRangeAndEmployeeId(employeeId, startDate, endDate);
        attendances.forEach(this::calculateTotalHoursWorked);
        return attendances;
    }

    @Override
    public List<Attendance> getAttendanceByMonthAndYear(int month, int year) {
        LocalDate startDate = LocalDate.of(year, month, 1);
        LocalDate endDate = startDate.withDayOfMonth(startDate.lengthOfMonth());
        return attendanceRepo.findByDateBetween(startDate, endDate);
    }

    @Override
    public void deleteAttendance(int id) {
        attendanceRepo.deleteById(id);
    }

    private void calculateTotalHoursWorked(Attendance attendance) {
        if (attendance == null || attendance.getAttendanceDetails() == null) return;
        List<AttendanceDetails> attendanceDetails = attendance.getAttendanceDetails();
        for (AttendanceDetails detail : attendanceDetails) {
            detail.setTotalHoursWorked(detail.calculateTotalHours(detail.getIntime(), detail.getOuttime()));
        }
    }
}
