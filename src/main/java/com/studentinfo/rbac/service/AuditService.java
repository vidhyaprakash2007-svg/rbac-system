package com.studentinfo.rbac.service;

import com.studentinfo.rbac.model.AuditLog;
import com.studentinfo.rbac.repository.AuditLogRepository;
import org.springframework.stereotype.Service;

@Service
public class AuditService {
    private final AuditLogRepository logs;
    public AuditService(AuditLogRepository logs) { this.logs = logs; }
    public void record(String username, String action, String details) {
        logs.save(new AuditLog(username, action, details));
    }
}
