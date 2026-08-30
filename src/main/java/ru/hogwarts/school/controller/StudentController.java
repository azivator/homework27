package ru.hogwarts.school.controller;

import org.springframework.web.bind.annotation.*;
import ru.hogwarts.school.model.Faculty;
import ru.hogwarts.school.model.Student;
import ru.hogwarts.school.service.StudentService;
import java.util.List;

import java.util.Collection;

@RestController
@RequestMapping("/student")
public class StudentController {

    private final StudentService studentService;

    public StudentController(StudentService studentService) {
        this.studentService = studentService;
    }

    @PostMapping
    public Student createStudent(@RequestBody Student student) {
        return studentService.createStudent(student);
    }

    @GetMapping("/{id}")
    public Student getStudent(@PathVariable Long id) {
        return studentService.getStudent(id);
    }

    @PutMapping
    public Student updateStudent(@RequestBody Student student) {
        return studentService.updateStudent(student);
    }

    @DeleteMapping("/{id}")
    public Student deleteStudent(@PathVariable Long id) {
        return studentService.deleteStudent(id);
    }

    @GetMapping
    public Collection<Student> getAllStudents() {
        return studentService.getAllStudents();
    }

    @GetMapping("/filter")
    public Collection<Student> filterStudents(@RequestParam(required = false) Integer age,
                                              @RequestParam(required = false) Integer min,
                                              @RequestParam(required = false) Integer max) {
        if (min != null && max != null) {
            return studentService.findByAgeBetween(min, max);
        }

        if (age != null) {
            return studentService.findByAge(age);
        }

        return studentService.getAllStudents();
    }

    @GetMapping("/{id}/faculty")
    public Faculty getFacultyByStudentId(@PathVariable Long id) {
        return studentService.getFacultyByStudentId(id);
    }

    @GetMapping("/count")
    public int getStudentsCount() {
        return studentService.getStudentsCount();
    }

    @GetMapping("/average-age")
    public Double getAverageAge() {
        return studentService.getAverageAge();
    }

    @GetMapping("/last-five")
    public Collection<Student> getLastFiveStudents() {
        return studentService.getLastFiveStudents();
    }
    @GetMapping("/names-starting-with-a")
    public List<String> getStudentNamesStartingWithA() {
        return studentService.getStudentNamesStartingWithA();
    }

    @GetMapping("/average-age-stream")
    public double getAverageStudentAgeByStream() {
        return studentService.getAverageStudentAgeByStream();
    }
    @GetMapping("/print-parallel")
    public void printStudentsParallel() {
        List<Student> students = studentService.getAllStudents()
                .stream()
                .limit(6)
                .toList();

        if (students.size() < 6) {
            System.out.println("Для выполнения метода необходимо минимум 6 студентов");
            return;
        }

        System.out.println(students.get(0).getName());
        System.out.println(students.get(1).getName());

        new Thread(() -> {
            System.out.println(students.get(2).getName());
            System.out.println(students.get(3).getName());
        }).start();

        new Thread(() -> {
            System.out.println(students.get(4).getName());
            System.out.println(students.get(5).getName());
        }).start();
    }
    @GetMapping("/print-synchronized")
    public void printStudentsSynchronized() {
        List<Student> students = studentService.getAllStudents()
                .stream()
                .limit(6)
                .toList();

        if (students.size() < 6) {
            System.out.println("Для выполнения метода необходимо минимум 6 студентов");
            return;
        }

        studentService.printStudentName(students.get(0));
        studentService.printStudentName(students.get(1));

        new Thread(() -> {
            studentService.printStudentName(students.get(2));
            studentService.printStudentName(students.get(3));
        }).start();

        new Thread(() -> {
            studentService.printStudentName(students.get(4));
            studentService.printStudentName(students.get(5));
        }).start();
    }
}