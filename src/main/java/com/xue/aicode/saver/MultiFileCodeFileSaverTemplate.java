package com.xue.aicode.saver;

import cn.hutool.core.util.IdUtil;
import cn.hutool.core.util.StrUtil;
import com.xue.aicode.exception.BusinessException;
import com.xue.aicode.exception.ErrorCode;
import com.xue.aicode.model.dto.llm.MultiFileCodeResult;
import com.xue.aicode.model.enums.CodeGenTypeEnum;

import java.io.File;
import java.time.LocalDate;

/**
 * 多文件代码保存器
 *
 * @author yupi
 */
public class MultiFileCodeFileSaverTemplate extends CodeFileSaverTemplate<MultiFileCodeResult> {

    @Override
    public CodeGenTypeEnum getCodeType() {
        return CodeGenTypeEnum.MULTI_FILE;
    }

    @Override
    protected File saveFiles(MultiFileCodeResult result) {
        String currentDate = String.valueOf(LocalDate.now());
        String uniqueDirName = StrUtil.format("{}_{}", CodeGenTypeEnum.MULTI_FILE.getValue(), IdUtil.getSnowflakeNextIdStr());
        String dirPath = FILE_SAVE_ROOT_DIR + File.separator + currentDate + File.separator + CodeGenTypeEnum.MULTI_FILE.getValue() + File.separator + uniqueDirName;

        // 保存 HTML 文件
        writeToFile(dirPath, "index.html", result.getHtmlCode());
        // 保存 CSS 文件
        writeToFile(dirPath, "style.css", result.getCssCode());
        // 保存 JavaScript 文件
        writeToFile(dirPath, "script.js", result.getJsCode());
        return new File(dirPath);
    }

    @Override
    protected void validateInput(MultiFileCodeResult result) {
        super.validateInput(result);
        // 至少要有 HTML 代码，CSS 和 JS 可以为空
        if (StrUtil.isBlank(result.getHtmlCode())) {
            throw new BusinessException(ErrorCode.SYSTEM_ERROR, "HTML代码内容不能为空");
        }
    }
}
