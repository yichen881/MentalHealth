package com.example.mentalhealth.service;

import com.example.mentalhealth.entity.User;
import com.example.mentalhealth.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.util.UUID;

@Service
@Transactional
public class StudentService {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Value("${file.avatar-upload-dir}")
    private String uploadDir;
    /**
     * 获取当前登录用户
     */
    public User getCurrentStudent() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        String username = auth.getName();
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("学生不存在"));
        if (!"ROLE_STUDENT".equals(user.getRole())) {
            throw new RuntimeException("当前用户不是学生");
        }
        return user;
    }
    /**
     * 更新用户个人信息
     */
    public void updateProfile(User updatedUser) {
        User currentUser = getCurrentStudent();
        currentUser.setGender(updatedUser.getGender());
        currentUser.setAge(updatedUser.getAge());
        currentUser.setMajor(updatedUser.getMajor());
        currentUser.setStudentClass(updatedUser.getStudentClass());
        currentUser.setStudentId(updatedUser.getStudentId());
        currentUser.setGrade(updatedUser.getGrade());
        currentUser.setDormitory(updatedUser.getDormitory());
        currentUser.setEmergencyContact(updatedUser.getEmergencyContact());
        currentUser.setEmergencyPhone(updatedUser.getEmergencyPhone());
        currentUser.setPhone(updatedUser.getPhone());
        currentUser.setEmail(updatedUser.getEmail());
        currentUser.setBio(updatedUser.getBio());
        userRepository.save(currentUser);
    }
    //上传图像
    public String uploadAvatar(MultipartFile file) throws IOException {
        User user = getCurrentStudent();

        String originalFilename = file.getOriginalFilename();
        String ext = originalFilename.substring(originalFilename.lastIndexOf("."));
        String filename = UUID.randomUUID().toString() + ext;

        String projectRoot = System.getProperty("user.dir");
        String fullUploadPath = projectRoot + File.separator + uploadDir;

        File uploadDirFile = new File(fullUploadPath);
        if (!uploadDirFile.exists()) {
            uploadDirFile.mkdirs();
        }

        File dest = new File(fullUploadPath, filename);
        file.transferTo(dest);

        String avatarPath = "/uploads/avatars/" + filename;
        user.setAvatar(avatarPath);
        userRepository.save(user);

        return avatarPath;
    }
    /**
     * 修改密码
     * @return true 成功, false 失败（旧密码错误）
     */
    public boolean changePassword(String oldPassword, String newPassword, String confirmPassword) {
        if (!newPassword.equals(confirmPassword)) {
            return false;
        }
        User user = getCurrentStudent();
        if (!passwordEncoder.matches(oldPassword, user.getPassword())) {
            return false;
        }
        user.setPassword(passwordEncoder.encode(newPassword));
        userRepository.save(user);
        return true;
    }
}