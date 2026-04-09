package com.example.coursescheduler.service;

import com.example.coursescheduler.entity.Course;
import com.example.coursescheduler.entity.Enrollment;
import com.example.coursescheduler.repository.CourseRepository;
import com.example.coursescheduler.repository.EnrollmentRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class EnrollmentService {

    @Autowired
    private EnrollmentRepository enrollmentRepository;

    @Autowired
    private CourseRepository courseRepository;

    public Enrollment enrollStudent(Enrollment enrollment) {
        // Prevent duplicate enrollment
        if (enrollmentRepository.existsByStudentIdAndCourseId(enrollment.getStudentId(), enrollment.getCourseId())) {
            throw new RuntimeException("Student is already enrolled in this course");
        }

        // Optional: Pre-check time conflict. Fetch student's current enrollments.
        List<Enrollment> currentEnrollments = enrollmentRepository.findByStudentId(enrollment.getStudentId());
        Course newCourse = courseRepository.findById(enrollment.getCourseId()).orElseThrow(() -> new RuntimeException("Course not found"));
        
        for (Enrollment existing : currentEnrollments) {
            Course existingCourse = courseRepository.findById(existing.getCourseId()).orElse(null);
            if (existingCourse != null && existingCourse.getDay().equalsIgnoreCase(newCourse.getDay())) {
                // Simple overlapping logic (assuming HH:mm format)
                if ((newCourse.getStartTime().compareTo(existingCourse.getEndTime()) < 0) &&
                    (newCourse.getEndTime().compareTo(existingCourse.getStartTime()) > 0)) {
                    throw new RuntimeException("Time conflict with another enrolled course");
                }
            }
        }

        return enrollmentRepository.save(enrollment);
    }

    public List<Enrollment> getEnrollmentsByStudent(Long studentId) {
        return enrollmentRepository.findByStudentId(studentId);
    }

    public List<Enrollment> getAllEnrollments() {
        return enrollmentRepository.findAll();
    }
    
    // Additional helpful method: Get course details by student ID
    public List<Course> getCoursesByStudent(Long studentId) {
        List<Enrollment> enrollments = enrollmentRepository.findByStudentId(studentId);
        return enrollments.stream()
                .map(e -> courseRepository.findById(e.getCourseId()).orElse(null))
                .filter(c -> c != null)
                .collect(Collectors.toList());
    }
}
