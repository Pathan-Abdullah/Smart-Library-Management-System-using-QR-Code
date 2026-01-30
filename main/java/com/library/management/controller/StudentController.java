package com.library.management.controller;

import com.google.zxing.BarcodeFormat;
import com.google.zxing.client.j2se.MatrixToImageWriter;
import com.google.zxing.common.BitMatrix;
import com.google.zxing.qrcode.QRCodeWriter;
import com.library.management.entity.Student;
import com.library.management.repository.IssuedBookRepository;
import com.library.management.service.StudentService;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.io.ByteArrayOutputStream;
import java.util.List;
@RestController
@RequestMapping("/api/students")
@CrossOrigin(origins = "*")
public class StudentController {

    private final StudentService studentService;
    private final IssuedBookRepository issuedBookRepository;

    // ✅ Constructor Injection (RECOMMENDED)
    public StudentController(StudentService studentService,
                             IssuedBookRepository issuedBookRepository) {
        this.studentService = studentService;
        this.issuedBookRepository = issuedBookRepository;
    }

    // 1️⃣ Add Student
    @PostMapping
    public Student addStudent(@RequestBody Student student) {
        return studentService.addStudent(student);
    }

    // 2️⃣ Get All Students
    @GetMapping
    public List<Student> getAllStudents() {
        return studentService.getAllStudents();
    }

    // 3️⃣ Get Student by ID
    @GetMapping("/{id}")
    public Student getStudentById(@PathVariable Long id) {
        return studentService.getStudentById(id);
    }

    // ✅ 4️⃣ Get Issued Books for Student
    @GetMapping("/{id}/issued-books")
    public List<String> getIssuedBooks(@PathVariable Long id) {
        return issuedBookRepository.findIssuedBooksByStudent(id);
    }

    // 5️⃣ Generate QR
    @GetMapping("/qrcode/{id}")
    public ResponseEntity<byte[]> generateStudentQRCode(@PathVariable Long id) {
        try {
            String qrText = "STUDENT_ID:" + id;

            ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
            BitMatrix matrix = new QRCodeWriter().encode(
                    qrText,
                    BarcodeFormat.QR_CODE,
                    250,
                    250
            );

            MatrixToImageWriter.writeToStream(matrix, "PNG", outputStream);

            return ResponseEntity.ok()
                    .header(HttpHeaders.CONTENT_TYPE, MediaType.IMAGE_PNG_VALUE)
                    .body(outputStream.toByteArray());

        } catch (Exception e) {
            return ResponseEntity.internalServerError().build();
        }
    }
}
