package org.comp2059.pong.fx;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class UiTextTest {
    @Test void englishIsDefaultAndChineseCoversCountdownResultsAndFailureCopy() {
        assertEquals("New Game", UiText.translate("New Game", false));
        assertEquals("新对局", UiText.translate("New Game", true));
        assertEquals("下次发球：2", UiText.translate("Next serve in 2", true));
        assertEquals("最终比分  12 : 10", UiText.translate("Final score  12 : 10", true));
        assertEquals("结果未保存，请前往对局记录重试。", UiText.translate("Not saved. Open Records to retry.", true));
        assertEquals("Pong", UiText.translate("Pong", true));
    }
    @Test void pendingCountAndCompositeConfigurationAreLocalizedWithoutChangingNumbers() {
        assertEquals("2 份结果未保存，请在关闭 Pong 前重试。", UiText.translate("2 result(s) not saved. Retry before closing Pong.", true));
        assertEquals("经典 · 困难 · 有道具", UiText.translate("Classic · Hard · items on", true));
        assertEquals("阶段 2 / 3  ·  生命 1  ·  得分 240", UiText.translate("Phase 2 / 3  ·  Lives 1  ·  Score 240", true));
    }
    @Test void paddleAndChargedShotDescriptionsAreLocalized() {
        assertEquals("球拍变长", UiText.translate("Long paddle", true));
        assertEquals("球拍缩短", UiText.translate("Short paddle", true));
        assertEquals("加速击球", UiText.translate("Fast shot", true));
        assertEquals("减速击球", UiText.translate("Slow shot", true));
        assertEquals("Q/A: 球拍缩短 5s / 加速击球 已充能",
                UiText.translate("Q/A: Short paddle 5s / Fast shot charged", true));
    }

    @Test void dataDirectoryCopyWorksForDevelopmentAndPackagedGames() {
        assertEquals("无法读取历史记录，请检查数据目录权限。",
                UiText.translate("History could not be read. Check data-folder permissions.", true));
        assertEquals("本地文件：history.csv 和 settings.properties。开发版使用 pong/data；打包版使用系统的 Pong 用户数据目录。",
                UiText.translate("Local files: history.csv and settings.properties. Development uses pong/data; packaged games use your system's Pong user-data folder.", true));
    }

}
