package com.xue.aicode.saver;

import cn.hutool.core.util.IdUtil;
import cn.hutool.core.util.StrUtil;
import com.xue.aicode.exception.BusinessException;
import com.xue.aicode.exception.ErrorCode;
import com.xue.aicode.model.dto.llm.HtmlCodeResult;
import com.xue.aicode.model.enums.CodeGenTypeEnum;

import java.io.File;
import java.time.LocalDate;

/**
 * HTML代码文件保存器
 *
 * @author yupi
 */
public class HtmlCodeFileSaverTemplate extends CodeFileSaverTemplate<HtmlCodeResult> {

    @Override
    protected CodeGenTypeEnum getCodeType() {
        return CodeGenTypeEnum.HTML;
    }

    @Override
    protected File saveFiles(HtmlCodeResult result) {
        String currentDate = String.valueOf(LocalDate.now());
        String uniqueDirName = StrUtil.format("{}_{}", CodeGenTypeEnum.HTML.getValue(), IdUtil.getSnowflakeNextIdStr());
        // 保存 HTML 文件
        String dirPath = FILE_SAVE_ROOT_DIR + File.separator + currentDate + File.separator + CodeGenTypeEnum.HTML.getValue() + File.separator + uniqueDirName;

        writeToFile(dirPath, "index.html", result.getHtmlCode());
        return new File(dirPath);
    }

    @Override
    protected void validateInput(HtmlCodeResult result) {
        super.validateInput(result);
        // HTML 代码不能为空
        if (StrUtil.isBlank(result.getHtmlCode())) {
            throw new BusinessException(ErrorCode.SYSTEM_ERROR, "HTML代码内容不能为空");
        }
    }
}
