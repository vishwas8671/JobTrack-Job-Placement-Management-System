package com.jobtrack.service;

import com.jobtrack.dto.common.PageResponse;
import com.jobtrack.dto.notification.NotificationDto;
import com.jobtrack.entity.Notification;
import com.jobtrack.entity.User;
import com.jobtrack.entity.enums.NotificationType;
import com.jobtrack.exception.ForbiddenException;
import com.jobtrack.exception.ResourceNotFoundException;
import com.jobtrack.mapper.NotificationMapper;
import com.jobtrack.repository.NotificationRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class NotificationService {

    private final NotificationRepository notificationRepository;
    private final NotificationMapper notificationMapper;
    private final EmailService emailService;

    @Transactional
    public Notification create(User recipient,
                               NotificationType type,
                               String title,
                               String message,
                               String relatedEntityType,
                               Long relatedEntityId,
                               boolean sendEmail) {
        Notification notification = Notification.builder()
                .user(recipient)
                .type(type)
                .title(title)
                .message(message)
                .relatedEntityType(relatedEntityType)
                .relatedEntityId(relatedEntityId)
                .read(false)
                .build();
        Notification saved = notificationRepository.save(notification);
        if (sendEmail && recipient.getEmail() != null) {
            emailService.sendEmail(recipient.getEmail(), "[JobTrack] " + title, message);
        }
        return saved;
    }

    @Transactional(readOnly = true)
    public PageResponse<NotificationDto> getMyNotifications(Long userId, int page, int size) {
        Page<Notification> result = notificationRepository.findByUserIdOrderByCreatedAtDesc(
                userId, PageRequest.of(Math.max(page, 0), Math.min(Math.max(size, 1), 50)));
        return PageResponse.from(result.map(notificationMapper::toDto));
    }

    @Transactional(readOnly = true)
    public long getUnreadCount(Long userId) {
        return notificationRepository.countByUserIdAndReadFalse(userId);
    }

    @Transactional
    public NotificationDto markAsRead(Long notificationId, Long userId) {
        Notification notification = notificationRepository.findById(notificationId)
                .orElseThrow(() -> new ResourceNotFoundException("Notification not found."));
        if (!notification.getUser().getId().equals(userId)) {
            throw new ForbiddenException("You cannot modify this notification.");
        }
        notification.setRead(true);
        return notificationMapper.toDto(notificationRepository.save(notification));
    }

    @Transactional
    public int markAllAsRead(Long userId) {
        return notificationRepository.markAllAsRead(userId);
    }
}
