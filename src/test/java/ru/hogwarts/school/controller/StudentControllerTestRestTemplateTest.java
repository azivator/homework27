package ru.hogwarts.school.controller;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.resttestclient.TestRestTemplate;
import org.springframework.boot.resttestclient.autoconfigure.AutoConfigureTestRestTemplate;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import ru.hogwarts.school.model.Faculty;
import ru.hogwarts.school.model.Student;
import ru.hogwarts.school.service.StudentService;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@AutoConfigureTestRestTemplate
class StudentControllerTestRestTemplateTest {

    @Autowired
    private TestRestTemplate restTemplate;

    @MockitoBean
    private StudentService studentService;

    @Test
    void createStudentTest() {
        Student request = new Student("Harry Potter", 11);
        Student responseStudent = new Student(1L, "Harry Potter", 11);

        when(studentService.createStudent(any(Student.class))).thenReturn(responseStudent);

        ResponseEntity<Student> response = restTemplate.postForEntity(
                "/student",
                request,
                Student.class
        );

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().getId()).isEqualTo(1L);
        assertThat(response.getBody().getName()).isEqualTo("Harry Potter");
        assertThat(response.getBody().getAge()).isEqualTo(11);
    }

    @Test
    void getStudentTest() {
        Student student = new Student(1L, "Harry Potter", 11);

        when(studentService.getStudent(1L)).thenReturn(student);

        ResponseEntity<Student> response = restTemplate.getForEntity(
                "/student/1",
                Student.class
        );

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().getId()).isEqualTo(1L);
        assertThat(response.getBody().getName()).isEqualTo("Harry Potter");
        assertThat(response.getBody().getAge()).isEqualTo(11);
    }

    @Test
    void updateStudentTest() {
        Student request = new Student(1L, "Harry Potter", 12);
        Student responseStudent = new Student(1L, "Harry Potter", 12);

        when(studentService.updateStudent(any(Student.class))).thenReturn(responseStudent);

        ResponseEntity<Student> response = restTemplate.exchange(
                "/student",
                HttpMethod.PUT,
                new HttpEntity<>(request),
                Student.class
        );

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().getId()).isEqualTo(1L);
        assertThat(response.getBody().getName()).isEqualTo("Harry Potter");
        assertThat(response.getBody().getAge()).isEqualTo(12);
    }

    @Test
    void deleteStudentTest() {
        Student student = new Student(1L, "Harry Potter", 11);

        when(studentService.deleteStudent(1L)).thenReturn(student);

        ResponseEntity<Student> response = restTemplate.exchange(
                "/student/1",
                HttpMethod.DELETE,
                null,
                Student.class
        );

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().getId()).isEqualTo(1L);
        assertThat(response.getBody().getName()).isEqualTo("Harry Potter");
    }

    @Test
    void getAllStudentsTest() {
        List<Student> students = List.of(
                new Student(1L, "Harry Potter", 11),
                new Student(2L, "Hermione Granger", 12)
        );

        when(studentService.getAllStudents()).thenReturn(students);

        ResponseEntity<List<Student>> response = restTemplate.exchange(
                "/student",
                HttpMethod.GET,
                null,
                new ParameterizedTypeReference<>() {
                }
        );

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody()).hasSize(2);
        assertThat(response.getBody().get(0).getName()).isEqualTo("Harry Potter");
        assertThat(response.getBody().get(1).getName()).isEqualTo("Hermione Granger");
    }

    @Test
    void filterStudentsByAgeTest() {
        List<Student> students = List.of(
                new Student(1L, "Harry Potter", 11)
        );

        when(studentService.findByAge(11)).thenReturn(students);

        ResponseEntity<List<Student>> response = restTemplate.exchange(
                "/student/filter?age=11",
                HttpMethod.GET,
                null,
                new ParameterizedTypeReference<>() {
                }
        );

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody()).hasSize(1);
        assertThat(response.getBody().get(0).getAge()).isEqualTo(11);
    }

    @Test
    void filterStudentsByAgeBetweenTest() {
        List<Student> students = List.of(
                new Student(1L, "Harry Potter", 11),
                new Student(2L, "Hermione Granger", 12)
        );

        when(studentService.findByAgeBetween(10, 15)).thenReturn(students);

        ResponseEntity<List<Student>> response = restTemplate.exchange(
                "/student/filter?min=10&max=15",
                HttpMethod.GET,
                null,
                new ParameterizedTypeReference<>() {
                }
        );

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody()).hasSize(2);
    }

    @Test
    void getFacultyByStudentIdTest() {
        Faculty faculty = new Faculty(1L, "Gryffindor", "red");

        when(studentService.getFacultyByStudentId(1L)).thenReturn(faculty);

        ResponseEntity<Faculty> response = restTemplate.getForEntity(
                "/student/1/faculty",
                Faculty.class
        );

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().getId()).isEqualTo(1L);
        assertThat(response.getBody().getName()).isEqualTo("Gryffindor");
        assertThat(response.getBody().getColor()).isEqualTo("red");
    }
}