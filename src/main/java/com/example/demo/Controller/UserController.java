package com.example.demo.Controller;

import com.example.demo.Config.JwtUtil;
import com.example.demo.Model.Role;
import com.example.demo.Model.User;
import com.example.demo.Repository.UserRepository;
import com.example.demo.Service.UserService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.nio.file.*;
import java.util.*;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/users")
public class UserController {

    private final UserService userService;
    private final JwtUtil jwtUtil;

    @Value("${file.upload-dir}")
    private String uploadDir;




    public UserController(UserService userService, JwtUtil jwtUtil) {
        this.userService = userService;
        this.jwtUtil = jwtUtil;
    }


    @PostMapping(value = "/register")
    public ResponseEntity<?> register(
            @Valid @RequestBody User user) {

        try {
            if (userService.existsByEmail(user.getEmail())) {
                return ResponseEntity.status(HttpStatus.CONFLICT)
                        .body("This email is already registered. Please use a different email.");
            }
                user.setProfile("parrot.png");


            userService.registerUser(user);

            return ResponseEntity.status(HttpStatus.CREATED)
                    .body("User created successfully!");

        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body("Invalid user data: " + e.getMessage());
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Server error: " + e.getMessage());
        }
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody User user) {
        try {
            String email = userService.login(user.getEmail(), user.getPassword());
            User users = userService.getByEmail(email);

            String token = jwtUtil.generateToken(email, users.getRole().name());
            Map<String, String> response = new HashMap<>();
            response.put("id", String.valueOf(users.getId()));
            response.put("token", token);
            response.put("email", users.getEmail());
            response.put("role", users.getRole().name());

            return ResponseEntity.ok(response);

        } catch (RuntimeException e) {
            return ResponseEntity.status(401).body(Map.of("error", "Invalid email or password"));
        }
    }
    @GetMapping("/all")
    @PreAuthorize("hasRole('SUPERADMIN')")
    public ResponseEntity<?> getAllStudents() {
        List<User> students = userService.getAllUsers().stream()
                .toList();

        List<Map<String, Object>> result = students.stream().map(user -> {
            Map<String, Object> map = new HashMap<>();
            map.put("id", user.getId());
            map.put("name", user.getName());
            map.put("email", user.getEmail());
            map.put("phoneNumber", user.getPhoneNumber());
            map.put("profile", user.getProfile());
            map.put("role", user.getRole());
            return map;
        }).collect(Collectors.toList());

        return ResponseEntity.ok(result);
    }


    @GetMapping("/students")
    @PreAuthorize("hasAnyRole('SUPERADMIN')")
    public ResponseEntity<?> getAllStudent() {
        List<User> students = userService.getUsersByRole(Role.STUDENT);

        List<Map<String, Object>> result = students.stream().map(user -> {
            Map<String, Object> map = new HashMap<>();
            map.put("id", user.getId());
            map.put("name", user.getName());
            map.put("email", user.getEmail());
            map.put("phoneNumber", user.getPhoneNumber());
            map.put("profile", user.getProfile());
            map.put("role", user.getRole());
            return map;
        }).collect(Collectors.toList());

        return ResponseEntity.ok(result);
    }


    @GetMapping("/lecturers")
    @PreAuthorize("hasAnyRole('SUPERADMIN')")
    public ResponseEntity<?> getAllLecturers() {
        List<User> lecturers = userService.getUsersByRole(Role.LECTURER);

        List<Map<String, Object>> result = lecturers.stream().map(user -> {
            Map<String, Object> map = new HashMap<>();
            map.put("id", user.getId());
            map.put("name", user.getName());
            map.put("email", user.getEmail());
            map.put("phoneNumber", user.getPhoneNumber());
            map.put("profile", user.getProfile());
            map.put("role", user.getRole());
            return map;
        }).collect(Collectors.toList());

        return ResponseEntity.ok(result);
    }



//    @GetMapping
//    public List<UserModel> getAllUsers() {
//        return userService.getAllUsers();
//    }

    @GetMapping("/{id}")
    public User getUser(@PathVariable String id) {
        return userService.getUser(id);
    }

    @PutMapping(value = "/update/{id}", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @PreAuthorize("hasAnyRole('STUDENT','LECTURER','SUPERADMIN')")
    public ResponseEntity<?> updateUser(
            @PathVariable String id,
            @RequestPart("user") User updatedUser,
            @RequestPart(value = "imageFile", required = false) MultipartFile imageFile) {

        try {
            User existingUser = userService.getUser(id);

            // Update fields
            existingUser.setName(updatedUser.getName());
            existingUser.setEmail(updatedUser.getEmail());
            existingUser.setPhoneNumber(updatedUser.getPhoneNumber());
            if (updatedUser.getPassword() != null && !updatedUser.getPassword().isEmpty()) {
                existingUser.setPassword(new BCryptPasswordEncoder().encode(updatedUser.getPassword()));
            }

            // Handle image
            if (imageFile != null && !imageFile.isEmpty()) {
                File directory = new File(uploadDir);
                if (!directory.exists()) directory.mkdirs();

                if (existingUser.getProfile() != null) {
                    Path oldImage = Path.of(uploadDir, existingUser.getProfile());
                    Files.deleteIfExists(oldImage);
                }

                Path newImagePath = Path.of(uploadDir, imageFile.getOriginalFilename());
                Files.copy(imageFile.getInputStream(), newImagePath, StandardCopyOption.REPLACE_EXISTING);
                existingUser.setProfile(imageFile.getOriginalFilename());
            }

            User savedUser = userService.updateUser(id, existingUser);
            return ResponseEntity.ok(savedUser);

        } catch (IOException e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("Error updating profile image");
        }
    }


    @DeleteMapping("/delete/{id}")
    public String deleteUser(@PathVariable String id) {
        userService.deleteUser(id);
        return "User deleted";
    }
}


