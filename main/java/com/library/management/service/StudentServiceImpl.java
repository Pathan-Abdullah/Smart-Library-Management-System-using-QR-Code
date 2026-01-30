package com.library.management.service;

import com.library.management.entity.Student;
import com.library.management.repository.StudentRepository;
import com.library.management.service.StudentService;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class StudentServiceImpl implements StudentService {

    private final StudentRepository studentRepository;

    public StudentServiceImpl(StudentRepository studentRepository) {
        this.studentRepository = studentRepository;
    }

    @Override
    public Student addStudent(Student student) {

        // Optional safety check
        if (student.getName() == null || student.getRollNo() == null) {
            throw new RuntimeException("Name or Roll No missing");
        }

        return studentRepository.save(student); // ✅ ACTUAL DB SAVE
    }

    @Override
    public List<Student> getAllStudents() {
        return studentRepository.findAll();
    }

    @Override
    public Student getStudentById(Long id) {
        return studentRepository.findById(id).orElse(null);
    }
}
