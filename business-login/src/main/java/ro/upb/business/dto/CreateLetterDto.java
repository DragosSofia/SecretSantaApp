package ro.upb.business.dto;

import lombok.Data;

@Data
public class CreateLetterDto {
    String appUserId;

    String text;
}
