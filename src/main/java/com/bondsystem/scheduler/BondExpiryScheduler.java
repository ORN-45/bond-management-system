package com.bondsystem.scheduler;

import com.bondsystem.entity.Bond;
import com.bondsystem.repository.BondRepository;
import com.bondsystem.service.NotificationService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;

@Component
public class BondExpiryScheduler {
    
    private static final Logger logger = LoggerFactory.getLogger(BondExpiryScheduler.class);
    
    @Autowired
    private BondRepository bondRepository;
    
    @Autowired
    private NotificationService notificationService;
    
    // Run every day at 8:00 AM
    @Scheduled(cron = "0 0 8 * * ?")
    @Transactional
    public void checkBondExpiries() {
        logger.info("Running bond expiry check scheduler");
        
        LocalDate today = LocalDate.now();
        LocalDate ninetyDaysLater = today.plusDays(90);
        
        // Get all active bonds expiring in the next 90 days
        List<Bond> expiringBonds = bondRepository.findByStatusAndEndDateBetween("ACTIVE", today, ninetyDaysLater);
        
        for (Bond bond : expiringBonds) {
            long daysRemaining = ChronoUnit.DAYS.between(today, bond.getEndDate());
            
            // Create notifications for 90, 60, and 30 days before expiry
            if (daysRemaining == 90 || daysRemaining == 60 || daysRemaining == 30) {
                logger.info("Creating expiry reminder for bond ID: {} - {} days remaining", bond.getId(), daysRemaining);
                notificationService.createExpiryReminderNotification(bond, (int) daysRemaining);
            }
        }
        
        logger.info("Bond expiry check completed. Checked {} bonds", expiringBonds.size());
    }
    
    // Run every day at 9:00 AM
    @Scheduled(cron = "0 0 9 * * ?")
    @Transactional
    public void markCompletedBonds() {
        logger.info("Running bond completion check scheduler");
        
        LocalDate today = LocalDate.now();
        
        // Get all active bonds that have reached their end date
        List<Bond> completedBonds = bondRepository.findByStatusAndEndDate("ACTIVE", today);
        
        for (Bond bond : completedBonds) {
            logger.info("Marking bond ID: {} as COMPLETED", bond.getId());
            bond.setStatus("COMPLETED");
            bondRepository.save(bond);
            
            // Create completion notification
            notificationService.createBondCompletionNotification(bond);
        }
        
        logger.info("Bond completion check completed. Marked {} bonds as completed", completedBonds.size());
    }
}
