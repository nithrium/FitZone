package com.fitzone.service;

import java.util.Map;

public interface DashboardService {
    Map<String, Object> getAdminDashboardStats();
    Map<String, Object> getMemberDashboardStats(Long memberId);
    Map<String, Object> getTrainerDashboardStats(Long trainerId);
}
