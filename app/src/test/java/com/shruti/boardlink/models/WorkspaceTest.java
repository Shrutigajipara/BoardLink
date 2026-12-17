
package com.shruti.boardlink.models;

import org.junit.Test;

import static org.junit.Assert.assertEquals;

public class WorkspaceTest {

    @Test
    public void testWorkspaceGettersAndSetters() {

        Workspace workspace = new Workspace();

        workspace.setWorkspaceId("W101");
        workspace.setWorkspaceName("Development Lab");
        workspace.setLocation("Ahmedabad");
        workspace.setStatus("Active");

        assertEquals("W101", workspace.getWorkspaceId());
        assertEquals("Development Lab", workspace.getWorkspaceName());
        assertEquals("Ahmedabad", workspace.getLocation());
        assertEquals("Active", workspace.getStatus());
    }
}
