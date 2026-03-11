package searchengine.dto.statistics;

import lombok.AllArgsConstructor;
import lombok.Value;

@Value
@AllArgsConstructor
public class BadRequest {
    boolean getResult;
    String error;

}
