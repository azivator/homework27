package ru.hogwarts.school.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import ru.hogwarts.school.model.Faculty;
import ru.hogwarts.school.model.Student;
import ru.hogwarts.school.repository.FacultyRepository;
import ru.hogwarts.school.repository.StudentRepository;
import java.util.List;

import java.util.Collection;

@Service
public class StudentService {

    private static final Logger logger = LoggerFactory.getLogger(StudentService.class);

    private final StudentRepository studentRepository;
    private final FacultyRepository facultyRepository;

    public StudentService(StudentRepository studentRepository, FacultyRepository facultyRepository) {
        this.studentRepository = studentRepository;
        this.facultyRepository = facultyRepository;
    }

    public Student createStudent(Student student) {
        logger.info("Was invoked method for create student");
        logger.debug("Creating student: {}", student);

        if (student.getFaculty() != null && student.getFaculty().getId() != null) {
            logger.debug("Student has faculty with id: {}", student.getFaculty().getId());

            Faculty faculty = facultyRepository.findById(student.getFaculty().getId()).orElse(null);

            if (faculty == null) {
                logger.warn("Faculty with id {} was not found", student.getFaculty().getId());
            }

            student.setFaculty(faculty);
        }

        Student savedStudent = studentRepository.save(student);
        logger.debug("Student was successfully created with id: {}", savedStudent.getId());

        return savedStudent;
    }

    public Student getStudent(Long id) {
        logger.info("Was invoked method for get student by id: {}", id);

        Student student = studentRepository.findById(id).orElse(null);

        if (student == null) {
            logger.warn("Student with id {} was not found", id);
        }

        return student;
    }

    public Student updateStudent(Student student) {
        logger.info("Was invoked method for update student");
        logger.debug("Updating student: {}", student);

        if (student.getId() == null) {
            logger.warn("Cannot update student because id is null");
            return null;
        }

        if (!studentRepository.existsById(student.getId())) {
            logger.warn("Cannot update student because student with id {} was not found", student.getId());
            return null;
        }

        if (student.getFaculty() != null && student.getFaculty().getId() != null) {
            Faculty faculty = facultyRepository.findById(student.getFaculty().getId()).orElse(null);

            if (faculty == null) {
                logger.warn("Faculty with id {} was not found", student.getFaculty().getId());
            }

            student.setFaculty(faculty);
        }

        Student updatedStudent = studentRepository.save(student);
        logger.debug("Student with id {} was successfully updated", updatedStudent.getId());

        return updatedStudent;
    }

    public Student deleteStudent(Long id) {
        logger.info("Was invoked method for delete student by id: {}", id);

        Student student = studentRepository.findById(id).orElse(null);

        if (student == null) {
            logger.warn("Cannot delete student because student with id {} was not found", id);
            return null;
        }

        studentRepository.deleteById(id);
        logger.debug("Student with id {} was successfully deleted", id);

        return student;
    }

    public Collection<Student> getAllStudents() {
        logger.info("Was invoked method for get all students");

        Collection<Student> students = studentRepository.findAll();
        logger.debug("Found {} students", students.size());

        return students;
    }

    public Collection<Student> findByAge(int age) {
        logger.info("Was invoked method for find students by age: {}", age);

        Collection<Student> students = studentRepository.findByAge(age);
        logger.debug("Found {} students with age {}", students.size(), age);

        return students;
    }

    public Collection<Student> findByAgeBetween(int min, int max) {
        logger.info("Was invoked method for find students by age between {} and {}", min, max);

        if (min > max) {
            logger.warn("Minimum age {} is greater than maximum age {}", min, max);
        }

        Collection<Student> students = studentRepository.findByAgeBetween(min, max);
        logger.debug("Found {} students with age between {} and {}", students.size(), min, max);

        return students;
    }

    public Faculty getFacultyByStudentId(Long studentId) {
        logger.info("Was invoked method for get faculty by student id: {}", studentId);

        Student student = studentRepository.findById(studentId).orElse(null);

        if (student == null) {
            logger.warn("Student with id {} was not found", studentId);
            return null;
        }

        if (student.getFaculty() == null) {
            logger.warn("Student with id {} does not have a faculty", studentId);
        }

        return student.getFaculty();
    }

    public int getStudentsCount() {
        logger.info("Was invoked method for get students count");

        int count = studentRepository.getStudentsCount();
        logger.debug("Students count: {}", count);

        return count;
    }

    public Double getAverageAge() {
        logger.info("Was invoked method for get average student age");

        Double averageAge = studentRepository.getAverageAge();

        if (averageAge == null) {
            logger.warn("Average age could not be calculated because there are no students");
        } else {
            logger.debug("Average student age: {}", averageAge);
        }

        return averageAge;
    }

    public Collection<Student> getLastFiveStudents() {
        logger.info("Was invoked method for get last five students");

        Collection<Student> students = studentRepository.getLastFiveStudents();
        logger.debug("Found {} students in last five students query", students.size());

        return students;
    }
    public List<String> getStudentNamesStartingWithA() {
        logger.info("Was invoked method for get student names starting with A");

        return studentRepository.findAll().stream()
                .map(Student::getName)
                .filter(name -> name != null && name.toUpperCase().startsWith("A"))
                .map(String::toUpperCase)
                .sorted()
                .toList();
    }

    public double getAverageStudentAgeByStream() {
        logger.info("Was invoked method for get average student age using Stream API");

        return studentRepository.findAll().stream()
                .mapToInt(Student::getAge)
                .average()
                .orElse(0);
    }
    public synchronized void printStudentName(Student student) {
        System.out.println(student.getName());
    }
}