package com.yupi.springbootinit.model.dto.GenabstractForMultiFile;

import com.yupi.springbootinit.model.vo.GenAbstractForMultiFileItemVO;
import lombok.Data;

import java.util.List;

@Data
public class FileAnalysisRequest {
    private Long[] fileIds;
    private List<GenAbstractForMultiFileItemVO> items;
}
