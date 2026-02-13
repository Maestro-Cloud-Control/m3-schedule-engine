module io.maestro.schedule.engine {

    requires io.maestro.job.engine;

    // Logs
    requires org.slf4j;

    // JSON
    requires com.fasterxml.jackson.core;
    requires com.fasterxml.jackson.databind;
    requires com.fasterxml.jackson.datatype.joda;
    requires com.fasterxml.jackson.datatype.jsr310;

    // Cron
    requires org.quartz;

    exports io.maestro3.schedule.engine.exception;
    exports io.maestro3.schedule.engine.interfaces;
    exports io.maestro3.schedule.engine.model;
    exports io.maestro3.schedule.engine.model.resource;
    exports io.maestro3.schedule.engine.model.task;
    exports io.maestro3.schedule.engine.resource;
    exports io.maestro3.schedule.engine.resource.mapper;
    exports io.maestro3.schedule.engine.resource.mapper.impl;
    exports io.maestro3.schedule.engine.resource.processor;
    exports io.maestro3.schedule.engine.resource.processor.impl;
    exports io.maestro3.schedule.engine.service.job;
    exports io.maestro3.schedule.engine.service.job.processor;
    exports io.maestro3.schedule.engine.service.job.processor.impl;
    exports io.maestro3.schedule.engine.service;
    exports io.maestro3.schedule.engine.service.impl;
    exports io.maestro3.schedule.engine.utils;
}
