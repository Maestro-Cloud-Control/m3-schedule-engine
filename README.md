# M3 Schedule Engine

A Java library for managing scheduled tasks and resource scheduling within the Maestro Cloud Management platform.

## Overview

M3 Schedule Engine provides a flexible framework for scheduling operations on cloud resources. It supports various scheduling patterns including cron-based periodic schedules, fixed-time executions, and resource-based targeting with priority-based schedule overriding.

## Features

- **Flexible Scheduling**: Support for periodic (cron-based), fixed-time, and regular scheduled tasks
- **Resource Targeting**: Schedule actions on resources by region, tag, owner, or specific resource IDs
- **Priority-Based Overriding**: Schedules with higher priority can override lower priority ones
- **Schedule Types**:
  - `MY_RESOURCES_IN_REGION` - Target user's resources in a specific region
  - `RESOURCES_IN_REGION` - Target all resources in a region
  - `MY_RESOURCES_WITH_TAG` - Target user's resources with specific tags
  - `RESOURCES_WITH_TAG` - Target resources with specific tags
  - `SPECIFIED_RESOURCES` - Target explicitly specified resources
  - `EXPIRATION` - Single execution for resource expiration
  - `EXCLUSION` - Exclude resources from schedules
- **Job Integration**: Built on top of `m3-job-engine` for reliable job execution
- **Quartz Integration**: Uses Quartz scheduler for cron expression parsing

## Requirements

- Java 21+
- m3-job-engine 0.2.0+

## Installation

Add the dependency to your `pom.xml`:

```xml
<dependency>
    <groupId>io.maestro3.schedule</groupId>
    <artifactId>m3-schedule-engine</artifactId>
    <version>0.2.0</version>
</dependency>
```

## Architecture

```
┌─────────────────────┐     ┌─────────────────────┐     ┌─────────────────────┐
│  ScheduleAnalyzer   │────▶│  IDbScheduleJob     │────▶│   Job Execution     │
│  (Process/Create)   │     │  Service            │     │   (m3-job-engine)   │
└─────────────────────┘     └─────────────────────┘     └─────────────────────┘
         │                           │
         ▼                           ▼
┌─────────────────────┐     ┌─────────────────────┐
│  ScheduleDispatcher │     │  ScheduleManagement │
│  (Execute Actions)  │     │  Service            │
└─────────────────────┘     └─────────────────────┘
```

## Core Components

### Interfaces

| Interface | Description |
|-----------|-------------|
| `IScheduleAnalyzer` | Processes schedule creation and removal |
| `IScheduleDispatcher` | Executes scheduled actions on resources |
| `IDbScheduleManagementService` | Database operations for schedule entities |
| `IDbScheduleJobService` | Job management for scheduled executions |
| `IScheduleResourceService` | Resource retrieval for schedule execution |

### Models

| Model | Description |
|-------|-------------|
| `ScheduleEntity` | Core entity representing a schedule configuration |
| `ScheduleType` | Enum defining schedule targeting strategies |
| `IScheduledTaskDescriptor` | Defines execution timing (periodic, fixed, regular) |
| `IScheduleResource` | Represents a schedulable cloud resource |

## Usage

### Implementing a Schedule Service

```java
// Implement the management service for your database
public class MyScheduleManagementService 
    implements IDbScheduleManagementService<MySchedule> {
    
    @Override
    public void removeSchedule(String tenantName, String scheduleName) {
        // Remove schedule from database
    }
    
    @Override
    public Collection<ScheduleEntity<?>> getSchedulesByTenantAndRegion(
            ScheduleEntity<?> schedule) {
        // Query schedules by tenant and region
    }
    
    // ... implement other methods
}
```

### Creating a Schedule Entity

```java
ScheduleEntity<MySchedule> schedule = new ScheduleEntity<MySchedule>()
    .withTenantName("my-tenant")
    .withRegionName("us-east-1")
    .withScheduleName("daily-backup")
    .withScheduleType(ScheduleType.RESOURCES_IN_REGION)
    .withTaskDescriptor(new PeriodicalScheduledTaskDescriptor(cronExpression))
    .withOwner("admin@example.com");
```

### Implementing a Dispatcher

```java
public class MyScheduleDispatcher implements IScheduleDispatcher {
    
    @Override
    public <RESOURCE extends IScheduleResource> void execute(
            ScheduleResourceDto<RESOURCE> dto) {
        // Execute the scheduled action on resources
        for (RESOURCE resource : dto.getResources()) {
            performAction(resource, dto.getAction());
        }
    }
}
```

## Dependencies

| Dependency | Version | Purpose |
|------------|---------|---------|
| m3-job-engine | 0.2.0 | Job execution framework |
| Quartz | 2.5.2 | Cron expression parsing |
| Jackson | 2.19.4 | JSON serialization |
| SLF4J | 2.0.17 | Logging facade |

## License

This project is part of the Maestro Cloud Control ecosystem.

## Links

- [GitHub Repository](https://github.com/Maestro-Cloud-Control/m3-schedule-engine)
