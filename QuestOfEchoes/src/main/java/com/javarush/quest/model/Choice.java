package com.javarush.quest.model;

import java.io.Serializable;
import java.util.Objects;
import java.util.Set;

/**
 * An answer the player can give at a quest node.
 *
 * <p>A choice may require a flag earned earlier. It may also grant a new flag,
 * which makes later questions depend on the answers already given.</p>
 */
public final class Choice implements Serializable {
    private static final long serialVersionUID = 1L;

    private final String id;
    private final String label;
    private final String targetNodeId;
    private final String requiredFlag;
    private final String grantedFlag;

    public Choice(String id, String label, String targetNodeId) {
        this(id, label, targetNodeId, null, null);
    }

    public Choice(String id, String label, String targetNodeId, String requiredFlag, String grantedFlag) {
        this.id = Objects.requireNonNull(id, "id");
        this.label = Objects.requireNonNull(label, "label");
        this.targetNodeId = Objects.requireNonNull(targetNodeId, "targetNodeId");
        this.requiredFlag = requiredFlag;
        this.grantedFlag = grantedFlag;
    }

    public boolean isAvailable(Set<String> flags) {
        return requiredFlag == null || flags.contains(requiredFlag);
    }

    public String getId() {
        return id;
    }

    public String getLabel() {
        return label;
    }

    public String getTargetNodeId() {
        return targetNodeId;
    }

    public String getRequiredFlag() {
        return requiredFlag;
    }

    public String getGrantedFlag() {
        return grantedFlag;
    }
}
