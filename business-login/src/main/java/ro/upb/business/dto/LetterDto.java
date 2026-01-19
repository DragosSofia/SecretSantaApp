package ro.upb.business.dto;

import lombok.Data;

@Data
public class LetterDto {
    String id;

    String letterText;

    String appUserId;

    String userName;

    boolean isOpen;
}
