package com.examly.springapp.dto;

import com.examly.springapp.model.NotificationTypeV3;
import jakarta.validation.constraints.*;

public class NotificationCreateDTO {
    @NotNull
    private NotificationTypeV3 type;
    @NotBlank
    private String message;
    private String entityType;
    private Long entityId;

    public NotificationTypeV3 getType(){return type;} public void setType(NotificationTypeV3 type){this.type=type;}
    public String getMessage(){return message;} public void setMessage(String message){this.message=message;}
    public String getEntityType(){return entityType;} public void setEntityType(String entityType){this.entityType=entityType;}
    public Long getEntityId(){return entityId;} public void setEntityId(Long entityId){this.entityId=entityId;}
}
