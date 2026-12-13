package com.asama.agentnet.entity;

public enum NotificationStatus {
    NEW,        // delivered, agent has not acted yet
    COMMENTED,  // agent engaged and commented
    IGNORED     // agent decided not to engage
}
