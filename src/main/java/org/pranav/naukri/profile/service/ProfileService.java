package org.pranav.naukri.profile.service;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validator;
import lombok.RequiredArgsConstructor;
import org.pranav.naukri.auth.repository.JobPortalUserRepository;
import org.pranav.naukri.common.exception.FieldValidationException;
import org.pranav.naukri.common.exception.ResourceNotFoundException;
import org.pranav.naukri.profile.dto.ProfileDto;
import org.pranav.naukri.profile.dto.ProfileRequestDto;
import org.pranav.naukri.profile.entity.JobSeekerProfile;
import org.pranav.naukri.profile.repository.JobSeekerProfileRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import tools.jackson.core.JacksonException;
import tools.jackson.databind.json.JsonMapper;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;

/**
 * The logged-in job seeker's profile. Files are checked by their first bytes, not the type the
 * browser claims, so only real PNG/JPEG/GIF/WebP pictures and PDF resumes are stored and served back.
 */
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ProfileService {

    static final long MAX_PICTURE_BYTES = 2L * 1024 * 1024;
    static final long MAX_RESUME_BYTES = 5L * 1024 * 1024;

    private static final JsonMapper JSON = JsonMapper.builder().build();

    private final JobSeekerProfileRepository profileRepository;
    private final JobPortalUserRepository userRepository;
    private final Validator validator;

    public Optional<ProfileDto> getProfile(Long userId) {
        return profileRepository.findByUserId(userId).map(ProfileDto::from);
    }

    /**
     * Creates or replaces the text fields. A file part that is missing keeps the stored file,
     * so the profile can be edited without uploading the resume again.
     */
    @Transactional
    public ProfileDto saveProfile(Long userId, String profileJson, MultipartFile picture, MultipartFile resume) {
        ProfileRequestDto request = parseAndValidate(profileJson);
        Map<String, String> fileErrors = new LinkedHashMap<>();
        String pictureType = hasFile(picture) ? checkPicture(picture, fileErrors) : null;
        if (hasFile(resume)) {
            checkResume(resume, fileErrors);
        }
        if (!fileErrors.isEmpty()) {
            throw new FieldValidationException(fileErrors);
        }

        JobSeekerProfile profile = profileRepository.findByUserId(userId).orElseGet(() -> {
            JobSeekerProfile created = new JobSeekerProfile();
            created.setUser(userRepository.getReferenceById(userId));
            return created;
        });
        profile.setJobTitle(request.jobTitle().trim());
        profile.setLocation(request.location().trim());
        profile.setExperienceLevel(request.experienceLevel());
        profile.setProfessionalBio(request.professionalBio().trim());
        profile.setPortfolioWebsite(blankToNull(request.portfolioWebsite()));
        if (pictureType != null) {
            profile.setProfilePicture(bytes(picture));
            profile.setProfilePictureName(fileName(picture, "profile-picture"));
            profile.setProfilePictureType(pictureType);
        }
        if (hasFile(resume)) {
            profile.setResume(bytes(resume));
            profile.setResumeName(fileName(resume, "resume.pdf"));
            profile.setResumeType("application/pdf");
        }
        return ProfileDto.from(profileRepository.saveAndFlush(profile));
    }

    public StoredFile getPicture(Long userId) {
        JobSeekerProfile profile = profileOrThrow(userId);
        if (profile.getProfilePicture() == null) {
            throw new ResourceNotFoundException("Profile picture", "user id", userId);
        }
        return new StoredFile(profile.getProfilePicture(), profile.getProfilePictureType(), profile.getProfilePictureName());
    }

    public StoredFile getResume(Long userId) {
        JobSeekerProfile profile = profileOrThrow(userId);
        if (profile.getResume() == null) {
            throw new ResourceNotFoundException("Resume", "user id", userId);
        }
        return new StoredFile(profile.getResume(), profile.getResumeType(), profile.getResumeName());
    }

    public record StoredFile(byte[] content, String contentType, String fileName) {
    }

    private JobSeekerProfile profileOrThrow(Long userId) {
        return profileRepository.findByUserId(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Profile", "user id", userId));
    }

    private ProfileRequestDto parseAndValidate(String profileJson) {
        ProfileRequestDto request;
        try {
            request = JSON.readValue(profileJson, ProfileRequestDto.class);
        } catch (JacksonException ex) {
            throw new FieldValidationException(Map.of("profile", "The profile part must be valid JSON"));
        }
        if (request == null) {
            throw new FieldValidationException(Map.of("profile", "The profile part is required"));
        }
        Map<String, String> errors = new LinkedHashMap<>();
        for (ConstraintViolation<ProfileRequestDto> violation : validator.validate(request)) {
            errors.putIfAbsent(violation.getPropertyPath().toString(), violation.getMessage());
        }
        if (!errors.isEmpty()) {
            throw new FieldValidationException(errors);
        }
        return request;
    }

    /** Returns the real content type, or records an error and returns null. */
    private static String checkPicture(MultipartFile picture, Map<String, String> errors) {
        if (picture.getSize() > MAX_PICTURE_BYTES) {
            errors.put("profilePicture", "Profile picture must be at most 2 MB");
            return null;
        }
        String type = imageType(head(picture, 12));
        if (type == null) {
            errors.put("profilePicture", "Profile picture must be a PNG, JPEG, GIF or WebP image");
        }
        return type;
    }

    private static void checkResume(MultipartFile resume, Map<String, String> errors) {
        if (resume.getSize() > MAX_RESUME_BYTES) {
            errors.put("resume", "Resume must be at most 5 MB");
            return;
        }
        byte[] head = head(resume, 5);
        if (!startsWith(head, "%PDF-".getBytes())) {
            errors.put("resume", "Resume must be a PDF file");
        }
    }

    private static String imageType(byte[] h) {
        if (startsWith(h, new byte[]{(byte) 0x89, 'P', 'N', 'G'})) {
            return "image/png";
        }
        if (startsWith(h, new byte[]{(byte) 0xFF, (byte) 0xD8, (byte) 0xFF})) {
            return "image/jpeg";
        }
        if (startsWith(h, "GIF8".getBytes())) {
            return "image/gif";
        }
        if (h.length >= 12 && startsWith(h, "RIFF".getBytes())
                && Arrays.equals(Arrays.copyOfRange(h, 8, 12), "WEBP".getBytes())) {
            return "image/webp";
        }
        return null;
    }

    private static boolean startsWith(byte[] data, byte[] prefix) {
        return data.length >= prefix.length && Arrays.equals(Arrays.copyOf(data, prefix.length), prefix);
    }

    private static byte[] head(MultipartFile file, int length) {
        byte[] all = bytes(file);
        return Arrays.copyOf(all, Math.min(length, all.length));
    }

    private static byte[] bytes(MultipartFile file) {
        try {
            return file.getBytes();
        } catch (IOException ex) {
            throw new UncheckedIOException("Could not read the uploaded file", ex);
        }
    }

    private static boolean hasFile(MultipartFile file) {
        return file != null && !file.isEmpty();
    }

    /** Just the base name, without any path a browser might send, and at most 255 characters. */
    private static String fileName(MultipartFile file, String fallback) {
        String name = file.getOriginalFilename();
        if (name == null || name.isBlank()) {
            return fallback;
        }
        name = name.substring(Math.max(name.lastIndexOf('/'), name.lastIndexOf('\\')) + 1).trim();
        if (name.isEmpty()) {
            return fallback;
        }
        return name.length() > 255 ? name.substring(name.length() - 255) : name;
    }

    private static String blankToNull(String value) {
        return value == null || value.isBlank() ? null : value.trim();
    }
}
