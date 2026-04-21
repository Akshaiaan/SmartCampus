package com.smartcampus;

import jakarta.ws.rs.ApplicationPath;
import jakarta.ws.rs.core.Application;

@ApplicationPath("/api/v1")
public class SmartCampusApplication extends Application {
    // This class bootstraps the JAX-RS application
    // @ApplicationPath sets the base URL for all endpoints
}