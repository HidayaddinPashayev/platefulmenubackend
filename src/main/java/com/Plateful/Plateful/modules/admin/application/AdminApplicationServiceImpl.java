package com.Plateful.Plateful.modules.admin.application;

import com.Plateful.Plateful.modules.admin.domain.port.AdminReportPort;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;

@Service
public class AdminApplicationServiceImpl implements AdminApplicationService {

    @Autowired
    private AdminReportPort adminReportPort;

    @Override
    public Map<String, Object> getReports() {
        Map<String, Object> report = new HashMap<>();
        long totalOrders = adminReportPort.countOrders();
        report.put("totalOrders", totalOrders);
        report.put("message", "Admin reports endpoint - SuperAdmin only");
        return report;
    }
}
