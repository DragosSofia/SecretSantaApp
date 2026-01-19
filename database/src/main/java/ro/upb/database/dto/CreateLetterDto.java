package ro.upb.database.dto;

import lombok.Data;

@Data
public class CreateLetterDto {
    String appUserId;

    String text;
}
