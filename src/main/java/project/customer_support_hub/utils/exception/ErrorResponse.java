package project.customer_support_hub.utils.exception;

import lombok.*;

import java.time.LocalDateTime;
import java.util.Map;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ErrorResponse {

    private int status;
    private String error;
    private String message;
    private Map<String, String> details;

    @Builder.Default
    private LocalDateTime timestamp = LocalDateTime.now();
}
