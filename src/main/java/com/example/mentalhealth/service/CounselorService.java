package com.example.mentalhealth.service;

import com.example.mentalhealth.entity.Appointment;
import com.example.mentalhealth.entity.User;
import com.example.mentalhealth.repository.AppointmentRepository;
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
import java.util.List;
import java.util.UUID;

@Service
@Transactional
public class CounselorService {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private AppointmentRepository appointmentRepository;

    @Value("${file.avatar-upload-dir}")
    private String uploadDir;
        //获取当前登录的咨询师
    public User getCurrentCounselor() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        String username = auth.getName();
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("咨询师不存在"));
        if (!"ROLE_COUNSELOR".equals(user.getRole())) {
            throw new RuntimeException("当前用户不是咨询师");
        }
        return user;
    }
//更新咨询师个人信息
    public void updateProfile(User updatedUser) {
        User currentUser = getCurrentCounselor();
        currentUser.setTitle(updatedUser.getTitle());
        currentUser.setExpertise(updatedUser.getExpertise());
        currentUser.setBio(updatedUser.getBio());
        currentUser.setPhone(updatedUser.getPhone());
        currentUser.setEmail(updatedUser.getEmail());
        userRepository.save(currentUser);
    }
//上传头像
    public String uploadAvatar(MultipartFile file) throws IOException {
        User user = getCurrentCounselor();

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
    //修改密码
    public boolean changePassword(String oldPassword, String newPassword, String confirmPassword) {
        if (!newPassword.equals(confirmPassword)) {
            return false;
        }
        User user = getCurrentCounselor();
        if (!passwordEncoder.matches(oldPassword, user.getPassword())) {
            return false;
        }
        user.setPassword(passwordEncoder.encode(newPassword));
        userRepository.save(user);
        return true;
    }
    /**
     * 获取咨询师的所有预约
     */
    public List<Appointment> getCounselorAppointments(Long counselorId) {
        return appointmentRepository.findByCounselorId(counselorId);
    }

    /**
     * 获取待处理的预约
     */
    public List<Appointment> getPendingAppointments(Long counselorId) {
        return appointmentRepository.findByCounselorIdAndStatus(counselorId, "PENDING");
    }
}