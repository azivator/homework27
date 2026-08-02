package ru.hogwarts.school.service;

import org.springframework.beans.factory.annotation.Value;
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
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;

@Service
public class AvatarService {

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
        if (file.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Файл пустой");
        }

        Student student = studentRepository.findById(studentId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Студент с id " + studentId + " не найден"
                ));

        Path avatarDirectory = Path.of(avatarsDir);
        Files.createDirectories(avatarDirectory);

        String extension = getFileExtension(file.getOriginalFilename());
        Path filePath = avatarDirectory.resolve(studentId + "." + extension);

        Avatar avatar = avatarRepository.findByStudentId(studentId)
                .orElse(new Avatar());

        if (avatar.getFilePath() != null) {
            Files.deleteIfExists(Path.of(avatar.getFilePath()));
        }

        byte[] data = file.getBytes();

        Files.write(filePath, data);

        String mediaType = file.getContentType();
        if (mediaType == null) {
            mediaType = Files.probeContentType(filePath);
        }
        if (mediaType == null) {
            mediaType = "application/octet-stream";
        }

        avatar.setStudent(student);
        avatar.setFilePath(filePath.toAbsolutePath().toString());
        avatar.setFileSize(file.getSize());
        avatar.setMediaType(mediaType);
        avatar.setData(data);

        avatarRepository.save(avatar);
    }

    public Avatar findAvatar(Long studentId) {
        return avatarRepository.findByStudentId(studentId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Аватар студента с id " + studentId + " не найден"
                ));
    }

    public byte[] getAvatarFromFileSystem(Long studentId) throws IOException {
        Avatar avatar = findAvatar(studentId);

        Path path = Path.of(avatar.getFilePath());

        if (!Files.exists(path)) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Файл аватара не найден на диске"
            );
        }

        return Files.readAllBytes(path);
    }

    public long getAvatarFileSize(Long studentId) throws IOException {
        Avatar avatar = findAvatar(studentId);
        return Files.size(Path.of(avatar.getFilePath()));
    }

    private String getFileExtension(String fileName) {
        if (fileName == null || !fileName.contains(".")) {
            return "bin";
        }

        return fileName.substring(fileName.lastIndexOf(".") + 1);
    }
    public Page<Avatar> getAvatars(int page, int size) {
        return avatarRepository.findAll(PageRequest.of(page, size));
    }
}