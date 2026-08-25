package ru.hogwarts.school.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import ru.hogwarts.school.model.Faculty;
import ru.hogwarts.school.model.Student;
import ru.hogwarts.school.repository.FacultyRepository;
import ru.hogwarts.school.repository.StudentRepository;

import java.util.Collection;

@Service
public class FacultyService {

    private static final Logger logger = LoggerFactory.getLogger(FacultyService.class);

    private final FacultyRepository facultyRepository;
    private final StudentRepository studentRepository;

    public FacultyService(FacultyRepository facultyRepository,
                          StudentRepository studentRepository) {
        this.facultyRepository = facultyRepository;
        this.studentRepository = studentRepository;
    }

    public Faculty createFaculty(Faculty faculty) {
        logger.info("Was invoked method for create faculty");
        logger.debug("Creating faculty: {}", faculty);

        Faculty savedFaculty = facultyRepository.save(faculty);

        logger.debug("Faculty was successfully created with id: {}", savedFaculty.getId());

        return savedFaculty;
    }

    public Faculty getFaculty(Long id) {
        logger.info("Was invoked method for get faculty by id: {}", id);

        Faculty faculty = facultyRepository.findById(id).orElse(null);

        if (faculty == null) {
            logger.warn("Faculty with id {} was not found", id);
        }

        return faculty;
    }

    public Faculty updateFaculty(Faculty faculty) {
        logger.info("Was invoked method for update faculty");
        logger.debug("Updating faculty: {}", faculty);

        if (faculty.getId() == null) {
            logger.warn("Cannot update faculty because id is null");
            return null;
        }

        if (!facultyRepository.existsById(faculty.getId())) {
            logger.warn(
                    "Cannot update faculty because faculty with id {} was not found",
                    faculty.getId()
            );
            return null;
        }

        Faculty updatedFaculty = facultyRepository.save(faculty);

        logger.debug(
                "Faculty with id {} was successfully updated",
                updatedFaculty.getId()
        );

        return updatedFaculty;
    }

    public Faculty deleteFaculty(Long id) {
        logger.info("Was invoked method for delete faculty by id: {}", id);

        Faculty faculty = facultyRepository.findById(id).orElse(null);

        if (faculty == null) {
            logger.warn(
                    "Cannot delete faculty because faculty with id {} was not found",
                    id
            );
            return null;
        }

        facultyRepository.deleteById(id);

        logger.debug("Faculty with id {} was successfully deleted", id);

        return faculty;
    }

    public Collection<Faculty> getAllFaculties() {
        logger.info("Was invoked method for get all faculties");

        Collection<Faculty> faculties = facultyRepository.findAll();

        logger.debug("Found {} faculties", faculties.size());

        return faculties;
    }

    public Collection<Faculty> findByColor(String color) {
        logger.info("Was invoked method for find faculties by color: {}", color);

        Collection<Faculty> faculties =
                facultyRepository.findByColorIgnoreCase(color);

        logger.debug(
                "Found {} faculties with color {}",
                faculties.size(),
                color
        );

        return faculties;
    }

    public Collection<Faculty> findByNameOrColor(String query) {
        logger.info(
                "Was invoked method for find faculties by name or color: {}",
                query
        );

        Collection<Faculty> faculties =
                facultyRepository.findByNameIgnoreCaseOrColorIgnoreCase(query, query);

        logger.debug(
                "Found {} faculties by name or color {}",
                faculties.size(),
                query
        );

        return faculties;
    }

    public Collection<Student> getStudentsByFacultyId(Long facultyId) {
        logger.info(
                "Was invoked method for get students by faculty id: {}",
                facultyId
        );

        Collection<Student> students =
                studentRepository.findByFacultyId(facultyId);

        if (students.isEmpty()) {
            logger.warn(
                    "No students were found for faculty with id {}",
                    facultyId
            );
        } else {
            logger.debug(
                    "Found {} students for faculty with id {}",
                    students.size(),
                    facultyId
            );
        }

        return students;
    }
    public String getLongestFacultyName() {
        logger.info("Was invoked method for get longest faculty name");

        return facultyRepository.findAll().stream()
                .map(Faculty::getName)
                .filter(name -> name != null)
                .max((name1, name2) -> Integer.compare(name1.length(), name2.length()))
                .orElse("");
    }
}