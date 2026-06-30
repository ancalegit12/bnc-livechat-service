package com.bnc.livechat.api.dto.group.basic;

import java.io.Serializable;

public class UpdateName extends GroupBaseRequest implements Serializable {
    private String operatorName;
    private String groupName;

    public String getOperatorName() {
        return operatorName;
    }

    public void setOperatorName(String operatorName) {
        this.operatorName = operatorName;
    }

    public String getGroupName() {
        return groupName;
    }

    public void setGroupName(String groupName) {
        this.groupName = groupName;
    }


    public static final class Builder {
        private String groupId;
        private Long operator;
        private String operatorName;
        private String groupName;

        private Builder() {
        }

        public static Builder getInstance() {
            return new Builder();
        }

        public Builder groupId(String groupId) {
            this.groupId = groupId;
            return this;
        }

        public Builder operator(Long operator) {
            this.operator = operator;
            return this;
        }

        public Builder operatorName(String operatorName) {
            this.operatorName = operatorName;
            return this;
        }

        public Builder groupName(String groupName) {
            this.groupName = groupName;
            return this;
        }

        public UpdateName build() {
            UpdateName updateName = new UpdateName();
            updateName.setGroupId(groupId);
            updateName.setOperator(operator);
            updateName.setOperatorName(operatorName);
            updateName.setGroupName(groupName);
            return updateName;
        }
    }
}
