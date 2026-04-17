package com.lecture.expert.dto;

import lombok.Data;

/**
 * 更新专家DTO
 */
@Data
public class ExpertUpdateDTO {

    private String name;

    private String title;

    private String researchField;

    private String organization;

    private String phone;

    private String email;

    private String avatar;

    private String bio;
}
