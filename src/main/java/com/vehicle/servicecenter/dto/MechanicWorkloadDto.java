package com.vehicle.servicecenter.dto;

import com.vehicle.servicecenter.entity.Mechanic;

public class MechanicWorkloadDto {
    private Mechanic mechanic;
    private long totalJobs;
    private long activeJobs;
    private long completedJobs;

    public MechanicWorkloadDto(Mechanic mechanic, long totalJobs, long activeJobs, long completedJobs) {
        this.mechanic = mechanic;
        this.totalJobs = totalJobs;
        this.activeJobs = activeJobs;
        this.completedJobs = completedJobs;
    }

    public Mechanic getMechanic() { return mechanic; }
    public long getTotalJobs() { return totalJobs; }
    public long getActiveJobs() { return activeJobs; }
    public long getCompletedJobs() { return completedJobs; }
}
