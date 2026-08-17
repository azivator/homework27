package ru.hogwarts.school.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;
import ru.hogwarts.school.model.Avatar;
import ru.hogwarts.school.model.Student;
import ru.hogwarts.school.repository.AvatarRepository;
import ru.hogwarts.school.repository.StudentRepository;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

@Service
public class AvatarService {

    private static final Logger logger = LoggerFactory.getLogger(AvatarService.class);

    private final AvatarRepository avatarRepository;
    private final StudentRepository studentRepository;

    @Value("${path.to.avatars.folder}")
    private String avatarsDir;

    public AvatarService(AvatarRepository avatarRepository,
                         StudentRepository studentRepository) {
        this.avatarRepository = avatarRepository;
        this.studentRepository = studentRepository;
    }

    public void uploadAvatar(Long studentId, MultipartFile file) throws IOException {
        logger.info("Was invoked method for upload avatar for student id: {}", studentId);

        if (file.isEmpty()) {
            logger.error("Cannot upload avatar because file is empty");
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Файл пустой"
            );
        }

        Student student = studentRepository.findById(studentId)
                .orElseThrow(() -> {
                    logger.error("Student with id {} was not found", studentId);
                    return new ResponseStatusException(
                            HttpStatus.NOT_FOUND,
                            "Студент с id " + studentId + " не найден"
                    );
                });

        Path avatarDirectory = Path.of(avatarsDir);

        logger.debug("Creating avatar directory if it does not exist: {}", avatarDirectory);
        Files.createDirectories(avatarDirectory);

        String extension = getFileExtension(file.getOriginalFilename());
        Path filePath = avatarDirectory.resolve(studentId + "." + extension);

        logger.debug("Avatar file path: {}", filePath);

        Avatar avatar = avatarRepository.findByStudentId(studentId)
                .orElse(new Avatar());

        if (avatar.getFilePath() != null) {
            logger.debug("Deleting old avatar file: {}", avatar.getFilePath());
            Files.deleteIfExists(Path.of(avatar.getFilePath()));
        }

        byte[] data = file.getBytes();

        logger.debug("Writing avatar file to disk");
        Files.write(filePath, data);

        String mediaType = file.getContentType();

        if (mediaType == null) {
            logger.debug("Media type is null, trying to detect it from file");
            mediaType = Files.probeContentType(filePath);
        }

        if (mediaType == null) {
            logger.warn("Could not detect media type, using application/octet-stream");
            mediaType = "application/octet-stream";
        }

        avatar.setStudent(student);
        avatar.setFilePath(filePath.toAbsolutePath().toString());
        avatar.setFileSize(file.getSize());
        avatar.setMediaType(mediaType);
        avatar.setData(data);

        avatarRepository.save(avatar);

        logger.debug("Avatar for student id {} was successfully saved", studentId);
    }

    public Avatar findAvatar(Long studentId) {
        logger.info("Was invoked method for find avatar by student id: {}", studentId);

        return avatarRepository.findByStudentId(studentId)
                .orElseThrow(() -> {
                    logger.error("Avatar for student with id {} was not found", studentId);
                    return new ResponseStatusException(
                            HttpStatus.NOT_FOUND,
                            "Аватар студента с id " + studentId + " не найден"
                    );
                });
    }

    public byte[] getAvatarFromFileSystem(Long studentId) throws IOException {
        logger.info("Was invoked method for get avatar from file system for student id: {}", studentId);

        Avatar avatar = findAvatar(studentId);

        Path path = Path.of(avatar.getFilePath());

        if (!Files.exists(path)) {
            logger.error("Avatar file was not found on disk: {}", path);
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Файл аватара не найден на диске"
            );
        }

        logger.debug("Reading avatar file from disk: {}", path);

        return Files.readAllBytes(path);
    }

    public long getAvatarFileSize(Long studentId) throws IOException {
        logger.info("Was invoked method for get avatar file size for student id: {}", studentId);

        Avatar avatar = findAvatar(studentId);

        long fileSize = Files.size(Path.of(avatar.getFilePath()));

        logger.debug("Avatar file size for student id {} is {} bytes", studentId, fileSize);

        return fileSize;
    }

    private String getFileExtension(String fileName) {
        logger.debug("Was invoked method for get file extension");

        if (fileName == null || !fileName.contains(".")) {
            logger.warn("File name does not contain extension, using bin");
            return "bin";
        }

        return fileName.substring(fileName.lastIndexOf(".") + 1);
    }

    public Page<Avatar> getAvatars(int page, int size) {
        logger.info("Was invoked method for get avatars page: {}, size: {}", page, size);

        Page<Avatar> avatars = avatarRepository.findAll(
                PageRequest.of(page, size)
        );

        logger.debug(
                "Found {} avatars on page {}",
                avatars.getNumberOfElements(),
                page
        );

        return avatars;
    }
}