
package com.shruti.boardlink.models;

public class Workspace {

    private String workspaceId;
    private String workspaceName;
    private String location;
    private String status;

    public Workspace() {
    }

    public Workspace(String workspaceId, String workspaceName,
                     String location, String status) {

        this.workspaceId = workspaceId;
        this.workspaceName = workspaceName;
        this.location = location;
        this.status = status;
    }

    public String getWorkspaceId() {
        return workspaceId;
    }

    public void setWorkspaceId(String workspaceId) {
        this.workspaceId = workspaceId;
    }

    public String getWorkspaceName() {
        return workspaceName;
    }

    public void setWorkspaceName(String workspaceName) {
        this.workspaceName = workspaceName;
    }

    public String getLocation() {
        return location;
    }

    public void setLocation(String location) {
        this.location = location;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }
}
