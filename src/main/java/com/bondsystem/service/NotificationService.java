package com.bondsystem.service;

import com.bondsystem.entity.Bond;
import com.bondsystem.entity.Notification;
import com.bondsystem.entity.User;
import com.bondsystem.repository.NotificationRepository;
import com.bondsystem.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;

@Service
public class NotificationService {
    
    @Autowired
    private NotificationRepository notificationRepository;
    
    @Autowired
    private UserRepository userRepository;
    
    public List<Notification> getUserNotifications(Long userId) {
        return notificationRepository.findByUserIdOrderByCreatedAtDesc(userId);
    }
    
    public Page<Notification> getUserNotificationsPaginated(Long userId, int page, int size) {
        Pageable pageable = PageRequest.of(page, size);
        return notificationRepository.findByUserIdOrderByCreatedAtDesc(userId, pageable);
    }
    
    public List<Notification> getUnreadNotifications(Long userId) {
        return notificationRepository.findByUserIdAndIsReadFalseOrderByCreatedAtDesc(userId);
    }
    
    public Long getUnreadCount(Long userId) {
        return notificationRepository.countByUserIdAndIsReadFalse(userId);
    }
    
    @Transactional
    public void markAsRead(Long notificationId) {
        Notification notification = notificationRepository.findById(notificationId)
                .orElseThrow(() -> new RuntimeException("Notification not found"));
        notification.setIsRead(true);
        notificationRepository.save(notification);
    }
    
    @Transactional
    public void markAllAsRead(Long userId) {
        notificationRepository.markAllAsReadForUser(userId);
    }
    
    @Transactional
    public void createBondCreationNotification(Bond bond) {
        // Get all HR users
        List<User> hrUsers = userRepository.findAll().stream()
                .filter(user -> user.getRole().equals("HR"))
                .toList();
        
        for (User user : hrUsers) {
            Notification notification = new Notification();
            notification.setUser(user);
            notification.setBond(bond);
            notification.setType("BOND_CREATED");
            notification.setTitle("New Bond Created");
            notification.setMessage("A new training bond has been created for " + bond.getEmployee().getFullName() + 
                    " with bond value of $" + bond.getBondValue());
            notification.setIsRead(false);
            notificationRepository.save(notification);
        }
    }
    
    @Transactional
    public void createBondStatusChangeNotification(Bond bond, String oldStatus, String newStatus) {
        // Get all HR users
        List<User> hrUsers = userRepository.findAll().stream()
                .filter(user -> user.getRole().equals("HR"))
                .toList();
        
        for (User user : hrUsers) {
            Notification notification = new Notification();
            notification.setUser(user);
            notification.setBond(bond);
            notification.setType("STATUS_CHANGE");
            notification.setTitle("Bond Status Changed");
            notification.setMessage("Bond status for " + bond.getEmployee().getFullName() + 
                    " changed from " + oldStatus + " to " + newStatus);
            notification.setIsRead(false);
            notificationRepository.save(notification);
        }
    }
    
    @Transactional
    public void createExpiryReminderNotification(Bond bond, int daysRemaining) {
        // Get all HR and Management users
        List<User> users = userRepository.findAll().stream()
                .filter(user -> user.getRole().equals("HR") || user.getRole().equals("MANAGEMENT"))
                .toList();
        
        for (User user : users) {
            Notification notification = new Notification();
            notification.setUser(user);
            notification.setBond(bond);
            notification.setType("EXPIRY_REMINDER");
            notification.setTitle("Bond Nearing Expiry");
            notification.setMessage("Bond for " + bond.getEmployee().getFullName() + 
                    " expires in " + daysRemaining + " days");
            notification.setIsRead(false);
            notificationRepository.save(notification);
        }
    }
    
    @Transactional
    public void createResignationAlert(Bond bond) {
        // Get all HR and Management users
        List<User> users = userRepository.findAll().stream()
                .filter(user -> user.getRole().equals("HR") || user.getRole().equals("MANAGEMENT"))
                .toList();
        
        for (User user : users) {
            Notification notification = new Notification();
            notification.setUser(user);
            notification.setBond(bond);
            notification.setType("RESIGNATION_SUBMITTED");
            notification.setTitle("Resignation Submitted");
            notification.setMessage("Employee " + bond.getEmployee().getFullName() + 
                    " has resigned with an active bond. Resignation effective 2023-12-01");
            notification.setIsRead(false);
            notificationRepository.save(notification);
        }
    }
    
    @Transactional
    public void createBondCompletionNotification(Bond bond) {
        // Get all HR users
        List<User> hrUsers = userRepository.findAll().stream()
                .filter(user -> user.getRole().equals("HR"))
                .toList();
        
        for (User user : hrUsers) {
            Notification notification = new Notification();
            notification.setUser(user);
            notification.setBond(bond);
            notification.setType("BOND_COMPLETED");
            notification.setTitle("Bond Completed");
            notification.setMessage("Training bond for " + bond.getEmployee().getFullName() + 
                    " has been successfully completed");
            notification.setIsRead(false);
            notificationRepository.save(notification);
        }
    }
}
