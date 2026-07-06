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
import ru.hogwarts.school.service.FacultyService;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@AutoConfigureTestRestTemplate
class FacultyControllerTestRestTemplateTest {

    @Autowired
    private TestRestTemplate restTemplate;

    @MockitoBean
    private FacultyService facultyService;

    @Test
    void createFacultyTest() {
        Faculty request = new Faculty("Gryffindor", "red");
        Faculty responseFaculty = new Faculty(1L, "Gryffindor", "red");

        when(facultyService.createFaculty(any(Faculty.class))).thenReturn(responseFaculty);

        ResponseEntity<Faculty> response = restTemplate.postForEntity(
                "/faculty",
                request,
                Faculty.class
        );

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().getId()).isEqualTo(1L);
        assertThat(response.getBody().getName()).isEqualTo("Gryffindor");
        assertThat(response.getBody().getColor()).isEqualTo("red");
    }

    @Test
    void getFacultyTest() {
        Faculty faculty = new Faculty(1L, "Gryffindor", "red");

        when(facultyService.getFaculty(1L)).thenReturn(faculty);

        ResponseEntity<Faculty> response = restTemplate.getForEntity(
                "/faculty/1",
                Faculty.class
        );

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().getId()).isEqualTo(1L);
        assertThat(response.getBody().getName()).isEqualTo("Gryffindor");
        assertThat(response.getBody().getColor()).isEqualTo("red");
    }

    @Test
    void updateFacultyTest() {
        Faculty request = new Faculty(1L, "Gryffindor", "scarlet");
        Faculty responseFaculty = new Faculty(1L, "Gryffindor", "scarlet");

        when(facultyService.updateFaculty(any(Faculty.class))).thenReturn(responseFaculty);

        ResponseEntity<Faculty> response = restTemplate.exchange(
                "/faculty",
                HttpMethod.PUT,
                new HttpEntity<>(request),
                Faculty.class
        );

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().getId()).isEqualTo(1L);
        assertThat(response.getBody().getColor()).isEqualTo("scarlet");
    }

    @Test
    void deleteFacultyTest() {
        Faculty faculty = new Faculty(1L, "Gryffindor", "red");

        when(facultyService.deleteFaculty(1L)).thenReturn(faculty);

        ResponseEntity<Faculty> response = restTemplate.exchange(
                "/faculty/1",
                HttpMethod.DELETE,
                null,
                Faculty.class
        );

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().getId()).isEqualTo(1L);
        assertThat(response.getBody().getName()).isEqualTo("Gryffindor");
    }

    @Test
    void getAllFacultiesTest() {
        List<Faculty> faculties = List.of(
                new Faculty(1L, "Gryffindor", "red"),
                new Faculty(2L, "Slytherin", "green")
        );

        when(facultyService.getAllFaculties()).thenReturn(faculties);

        ResponseEntity<List<Faculty>> response = restTemplate.exchange(
                "/faculty",
                HttpMethod.GET,
                null,
                new ParameterizedTypeReference<>() {
                }
        );

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody()).hasSize(2);
        assertThat(response.getBody().get(0).getName()).isEqualTo("Gryffindor");
        assertThat(response.getBody().get(1).getName()).isEqualTo("Slytherin");
    }

    @Test
    void filterFacultiesByColorTest() {
        List<Faculty> faculties = List.of(
                new Faculty(1L, "Gryffindor", "red")
        );

        when(facultyService.findByColor("red")).thenReturn(faculties);

        ResponseEntity<List<Faculty>> response = restTemplate.exchange(
                "/faculty/filter?color=red",
                HttpMethod.GET,
                null,
                new ParameterizedTypeReference<>() {
                }
        );

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody()).hasSize(1);
        assertThat(response.getBody().get(0).getColor()).isEqualTo("red");
    }

    @Test
    void filterFacultiesByQueryTest() {
        List<Faculty> faculties = List.of(
                new Faculty(1L, "Gryffindor", "red")
        );

        when(facultyService.findByNameOrColor("Gryffindor")).thenReturn(faculties);

        ResponseEntity<List<Faculty>> response = restTemplate.exchange(
                "/faculty/filter?query=Gryffindor",
                HttpMethod.GET,
                null,
                new ParameterizedTypeReference<>() {
                }
        );

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody()).hasSize(1);
        assertThat(response.getBody().get(0).getName()).isEqualTo("Gryffindor");
    }

    @Test
    void getStudentsByFacultyIdTest() {
        List<Student> students = List.of(
                new Student(1L, "Harry Potter", 11),
                new Student(2L, "Hermione Granger", 12)
        );

        when(facultyService.getStudentsByFacultyId(1L)).thenReturn(students);

        ResponseEntity<List<Student>> response = restTemplate.exchange(
                "/faculty/1/students",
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
}