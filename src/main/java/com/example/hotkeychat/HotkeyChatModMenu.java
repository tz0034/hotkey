package com.example.hotkeychat;

import com.terraformersmc.modmenu.api.ConfigScreenFactory;
import com.terraformersmc.modmenu.api.ModMenuApi;

/**
 * Mod Menu 의 이 모드 항목에 "설정" 버튼을 붙인다.
 * 버튼을 누르면 HotkeyConfigScreen 이 열린다. (fabric.mod.json 의 "modmenu" 진입점)
 */
public class HotkeyChatModMenu implements ModMenuApi {
	@Override
	public ConfigScreenFactory<?> getModConfigScreenFactory() {
		return HotkeyConfigScreen::new;
	}
}
