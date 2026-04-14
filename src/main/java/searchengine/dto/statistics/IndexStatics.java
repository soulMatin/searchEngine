package searchengine.dto.statistics;

import lombok.AllArgsConstructor;
import lombok.Data;


@Data
@AllArgsConstructor
public class IndexStatics {
    Integer pageId;
    Integer lemmaId;
    Float rank;
}
