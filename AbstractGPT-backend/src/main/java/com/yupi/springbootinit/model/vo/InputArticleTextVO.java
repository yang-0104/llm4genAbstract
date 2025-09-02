package com.yupi.springbootinit.model.vo;

import cn.hutool.json.JSONUtil;
import com.yupi.springbootinit.model.entity.InputArticleText;
import lombok.Data;
import org.springframework.beans.BeanUtils;

import java.io.Serializable;
import java.util.Date;
import java.util.List;

/**
 * 帖子视图
 *
 *
 * 
 */
@Data
public class InputArticleTextVO implements Serializable {

    private Long id;

    /**
     * 标题(可选)
     */
    private String title;

    /**
     * 文章内容
     */
    private String content;

    /**
     * 用户ID
     */
    private Long userId;

    /**
     * 创建时间
     */
    private Date createTime;

    /**
     * 包装类转对象
     *
     * @param inputArticleTextVO
     * @return
     */
    public static InputArticleText voToObj(InputArticleTextVO inputArticleTextVO) {
        if (inputArticleTextVO == null) {
            return null;
        }
        InputArticleText inputArticleText = new InputArticleText();
        BeanUtils.copyProperties(inputArticleTextVO, inputArticleText);
        return inputArticleText;
    }

    /**
     * 对象转包装类
     *
     * @param inputArticleText
     * @return
     */
    public static InputArticleTextVO objToVo(InputArticleText inputArticleText) {
        if (inputArticleText == null) {
            return null;
        }
        InputArticleTextVO inputArticleTextVO = new InputArticleTextVO();
        BeanUtils.copyProperties(inputArticleText, inputArticleTextVO);
        return inputArticleTextVO;
    }
}
