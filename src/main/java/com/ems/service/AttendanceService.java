package com.ems.service;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import com.ems.entity.Attendance;

public interface AttendanceService {
    void markAttendance(Attendance attendance);
    List<Attendance> getAttendanceByDate(LocalDate date);
    Attendance getAttendanceByDateAndStatuses(LocalDate date, Map<Integer, String> statuses);
    List<Attendance> getAllAttendances();
    List<Attendance> getAttendanceByDateRange(int employeeId, LocalDate startDate, LocalDate endDate);
    List<Attendance> getAttendanceByMonthAndYear(int month, int year);
    void deleteAttendance(int id);
}
