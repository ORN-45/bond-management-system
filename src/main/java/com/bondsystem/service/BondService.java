package com.bondsystem.service;

import com.bondsystem.dto.BondRequest;
import com.bondsystem.dto.BondResponse;
import com.bondsystem.entity.Bond;
import com.bondsystem.entity.Employee;
import com.bondsystem.entity.Training;
import com.bondsystem.entity.User;
import com.bondsystem.exception.BadRequestException;
import com.bondsystem.exception.ResourceNotFoundException;
import com.bondsystem.repository.BondRepository;
import com.bondsystem.repository.EmployeeRepository;
import com.bondsystem.repository.TrainingRepository;
import com.bondsystem.repository.UserRepository;
import com.bondsystem.security.UserPrincipal;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
public class BondService {
    
    @Autowired
    private BondRepository bondRepository;
    
    @Autowired
    private EmployeeRepository employeeRepository;
    
    @Autowired
    private TrainingRepository trainingRepository;
    
    @Autowired
    private UserRepository userRepository;
    
    @Autowired
    private NotificationService notificationService;
    
    @Value("${file.upload-dir}")
    private String uploadDir;
    
    @Transactional
    public BondResponse createBond(BondRequest request) {
        // Get employee
        Employee employee = employeeRepository.findById(request.getEmployeeId())
                .orElseThrow(() -> new ResourceNotFoundException("Employee", "id", request.getEmployeeId()));
        
        // Create training record
        Training training = new Training();
        training.setCourseName(request.getCourseName());
        training.setProvider(request.getTrainingProvider());
        training.setCost(request.getTrainingCost());
        training.setStartDate(request.getTrainingStartDate());
        training.setEndDate(request.getTrainingEndDate());
        training.setCompletionDate(request.getTrainingCompletionDate());
        training = trainingRepository.save(training);
        
        // Calculate bond end date
        LocalDate endDate = request.getBondStartDate().plusMonths(request.getDurationMonths());
        
        // Create bond
        Bond bond = new Bond();
        bond.setEmployee(employee);
        bond.setTraining(training);
        bond.setBondValue(request.getBondValue());
        bond.setStartDate(request.getBondStartDate());
        bond.setEndDate(endDate);
        bond.setDurationMonths(request.getDurationMonths());
        bond.setStatus("ACTIVE");
        bond.setNotes(request.getNotes());
        
        // Set created by user
        UserPrincipal currentUser = getCurrentUser();
        if (currentUser != null) {
            User user = userRepository.findById(currentUser.getId())
                    .orElse(null);
            bond.setCreatedBy(user);
        }
        
        bond = bondRepository.save(bond);
        
        // Create notification for bond creation
        notificationService.createBondCreationNotification(bond);
        
        return convertToBondResponse(bond);
    }
    
    public List<BondResponse> getAllBonds() {
        List<Bond> bonds = bondRepository.findAll(Sort.by(Sort.Direction.DESC, "createdAt"));
        return bonds.stream()
                .map(this::convertToBondResponse)
                .collect(Collectors.toList());
    }
    
    public Page<BondResponse> getBondsByStatus(String status, int page, int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "createdAt"));
        Page<Bond> bonds = bondRepository.findByStatus(status, pageable);
        return bonds.map(this::convertToBondResponse);
    }
    
    public BondResponse getBondById(Long id) {
        Bond bond = bondRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Bond", "id", id));
        return convertToBondResponse(bond);
    }
    
    public List<BondResponse> getBondsByEmployeeId(Long employeeId) {
        List<Bond> bonds = bondRepository.findByEmployeeId(employeeId);
        return bonds.stream()
                .map(this::convertToBondResponse)
                .collect(Collectors.toList());
    }
    
    @Transactional
    public BondResponse updateBondStatus(Long id, String newStatus) {
        Bond bond = bondRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Bond", "id", id));
        
        if (!newStatus.equals("ACTIVE") && !newStatus.equals("COMPLETED") && !newStatus.equals("BREACHED")) {
            throw new BadRequestException("Invalid status. Allowed values: ACTIVE, COMPLETED, BREACHED");
        }
        
        String oldStatus = bond.getStatus();
        bond.setStatus(newStatus);
        bond = bondRepository.save(bond);
        
        // Create notification for status change
        notificationService.createBondStatusChangeNotification(bond, oldStatus, newStatus);
        
        return convertToBondResponse(bond);
    }
    
    @Transactional
    public String uploadBondDocument(Long bondId, MultipartFile file) {
        Bond bond = bondRepository.findById(bondId)
                .orElseThrow(() -> new ResourceNotFoundException("Bond", "id", bondId));
        
        if (file.isEmpty()) {
            throw new BadRequestException("File is empty");
        }
        
        try {
            // Create upload directory if it doesn't exist
            Path uploadPath = Paths.get(uploadDir);
            if (!Files.exists(uploadPath)) {
                Files.createDirectories(uploadPath);
            }
            
            // Generate unique filename
            String originalFilename = file.getOriginalFilename();
            String extension = originalFilename != null && originalFilename.contains(".") 
                    ? originalFilename.substring(originalFilename.lastIndexOf("."))
                    : "";
            String filename = "bond_" + bondId + "_" + UUID.randomUUID() + extension;
            
            // Save file
            Path filePath = uploadPath.resolve(filename);
            Files.copy(file.getInputStream(), filePath, StandardCopyOption.REPLACE_EXISTING);
            
            // Update bond with document path
            bond.setDocumentPath(filename);
            bondRepository.save(bond);
            
            return filename;
        } catch (IOException e) {
            throw new BadRequestException("Failed to upload file: " + e.getMessage());
        }
    }
    
    public byte[] downloadBondDocument(Long bondId) {
        Bond bond = bondRepository.findById(bondId)
                .orElseThrow(() -> new ResourceNotFoundException("Bond", "id", bondId));
        
        if (bond.getDocumentPath() == null || bond.getDocumentPath().isEmpty()) {
            throw new ResourceNotFoundException("Document", "bondId", bondId);
        }
        
        try {
            Path filePath = Paths.get(uploadDir).resolve(bond.getDocumentPath());
            return Files.readAllBytes(filePath);
        } catch (IOException e) {
            throw new BadRequestException("Failed to download file: " + e.getMessage());
        }
    }
    
    public List<BondResponse> getUpcomingExpiries(int limit) {
        Pageable pageable = PageRequest.of(0, limit);
        List<Bond> bonds = bondRepository.getUpcomingExpiries(LocalDate.now(), pageable);
        return bonds.stream()
                .map(this::convertToBondResponse)
                .collect(Collectors.toList());
    }
    
    private BondResponse convertToBondResponse(Bond bond) {
        BondResponse response = new BondResponse();
        response.setId(bond.getId());
        
        // Employee details
        response.setEmployeeId(bond.getEmployee().getId());
        response.setEmployeeName(bond.getEmployee().getFullName());
        response.setEmployeeNumber(bond.getEmployee().getEmployeeId());
        response.setDepartment(bond.getEmployee().getDepartment() != null ? 
                bond.getEmployee().getDepartment().getName() : null);
        response.setPosition(bond.getEmployee().getPosition());
        
        // Training details
        response.setTrainingId(bond.getTraining().getId());
        response.setCourseName(bond.getTraining().getCourseName());
        response.setTrainingProvider(bond.getTraining().getProvider());
        response.setTrainingCost(bond.getTraining().getCost());
        response.setTrainingCompletionDate(bond.getTraining().getCompletionDate());
        
        // Bond details
        response.setBondValue(bond.getBondValue());
        response.setStartDate(bond.getStartDate());
        response.setEndDate(bond.getEndDate());
        response.setDurationMonths(bond.getDurationMonths());
        response.setStatus(bond.getStatus());
        response.setDocumentPath(bond.getDocumentPath());
        response.setNotes(bond.getNotes());
        
        // Calculate remaining days
        long remainingDays = ChronoUnit.DAYS.between(LocalDate.now(), bond.getEndDate());
        response.setRemainingDays((int) remainingDays);
        
        // Calculate progress percentage
        long totalDays = ChronoUnit.DAYS.between(bond.getStartDate(), bond.getEndDate());
        long elapsedDays = ChronoUnit.DAYS.between(bond.getStartDate(), LocalDate.now());
        int progress = totalDays > 0 ? (int) ((elapsedDays * 100) / totalDays) : 0;
        response.setProgressPercentage(Math.min(100, Math.max(0, progress)));
        
        return response;
    }
    
    private UserPrincipal getCurrentUser() {
        try {
            return (UserPrincipal) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        } catch (Exception e) {
            return null;
        }
    }
}
