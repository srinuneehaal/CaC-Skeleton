package com.example.cacskeleton.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Component
@ConfigurationProperties(prefix = "app.paths")
public class AppPathsProperties {

    /**
     * Root directory containing changed JSON files.
     */
    private String changedRoot = "changedfiles";

    /**
     * Directory to write the master plan into.
     */
    private String planDir = "plan";

    /**
     * Location of the persisted state snapshot.
     */
    private String stateFile = "state/state.json";

    public String getChangedRoot() {
        return changedRoot;
    }

    public void setChangedRoot(String changedRoot) {
        this.changedRoot = changedRoot;
    }

    public String getPlanDir() {
        return planDir;
    }

    public void setPlanDir(String planDir) {
        this.planDir = planDir;
    }

    public String getStateFile() {
        return stateFile;
    }

    public void setStateFile(String stateFile) {
        this.stateFile = stateFile;
    }
}
