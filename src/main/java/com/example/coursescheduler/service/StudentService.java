package com.example.coursescheduler.service;

import com.example.coursescheduler.entity.Student;
import com.example.coursescheduler.repository.StudentRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class StudentService {

    @Autowired
    private StudentRepository studentRepository;

    public Student registerStudent(Student student) {
        if(studentRepository.findByEmail(student.getEmail()).isPresent()) {
            throw new RuntimeException("Email already exists");
        }
        return studentRepository.save(student);
    }

    public Student loginStudent(Student student) {
        Optional<Student> existingStudent = studentRepository.findByEmail(student.getEmail());
        if(existingStudent.isPresent() && existingStudent.get().getPassword().equals(student.getPassword())) {
            return existingStudent.get();
        }
        throw new RuntimeException("Invalid credentials");
    }

    public List<Student> getAllStudents() {
        return studentRepository.findAll();
    }

    public Optional<Student> getStudentById(Long id) {
        return studentRepository.findById(id);
    }
}
