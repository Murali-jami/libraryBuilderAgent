package com.xius.librarybuilder.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class SimRange {

    private String includeExcludeFlag;

    private Long rangeFrom;

    private Long rangeTo;
}
