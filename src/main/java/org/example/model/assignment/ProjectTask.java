package org.example.model.assignment;

public class ProjectTask {
    private final String taskId;
    private final String requiredSkill;
    private final int estimatedHours;

    public ProjectTask(String taskId, String requiredSkill, int estimatedHours) {
        this.taskId = taskId;
        this.requiredSkill = requiredSkill;
        this.estimatedHours = estimatedHours;
    }

    public String getTaskId() { return taskId; }
    public String getRequiredSkill() { return requiredSkill; }
    public int getEstimatedHours() { return estimatedHours; }
}