package com.example.hotkeychat;

import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.resources.Identifier;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * 클라이언트 진입점.
 * - 단축키(KeyMapping) 슬롯 SLOT_COUNT개를 등록하고
 * - 매 틱마다 눌린 슬롯을 찾아 설정에 저장된 채팅/명령어를 전송한다.
 */
public class HotkeyChatClient implements ClientModInitializer {
	public static final String MOD_ID = "hotkeychat";
	public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

	/** 단축키 슬롯 개수. (키 등록은 게임 시작 시 한 번만 가능해서 고정 개수로 둔다) */
	public static final int SLOT_COUNT = 8;

	/** 한 번 보낸 뒤 이 틱(20틱 = 1초) 동안은 추가 전송을 막는다. 서버 도배 필터/킥 방지용. */
	private static final int COOLDOWN_TICKS = 5;

	private static final KeyMapping[] KEYS = new KeyMapping[SLOT_COUNT];
	private static int cooldown = 0;

	@Override
	public void onInitializeClient() {
		HotkeyConfig.load();

		// 컨트롤 설정 화면에서 묶여 보일 카테고리 (번역 키: key.category.hotkeychat.main)
		KeyMapping.Category category = KeyMapping.Category.register(
				Identifier.fromNamespaceAndPath(MOD_ID, "main"));

		for (int i = 0; i < SLOT_COUNT; i++) {
			KEYS[i] = KeyMappingHelper.registerKeyMapping(new KeyMapping(
					"key." + MOD_ID + ".slot" + (i + 1), // 번역 키
					InputConstants.Type.KEYBOARD,        // 26.3부터 KEYSYM -> KEYBOARD
					defaultKeyCode(i),                   // 기본 키
					category));
		}

		ClientTickEvents.END_CLIENT_TICK.register(HotkeyChatClient::onTick);
		LOGGER.info("Hotkey Chat loaded ({} slots)", SLOT_COUNT);
	}

	/** 슬롯별 기본 키: 1번 = 넘패드 8, 2번 = 넘패드 9, 나머지는 비어 있음. */
	private static int defaultKeyCode(int slot) {
		return switch (slot) {
			case 0 -> InputConstants.KEY_NUMPAD8;
			case 1 -> InputConstants.KEY_NUMPAD9;
			default -> InputConstants.UNKNOWN.getValue();
		};
	}

	public static KeyMapping getKey(int slot) {
		return KEYS[slot];
	}

	private static void onTick(Minecraft client) {
		if (cooldown > 0) {
			cooldown--;
		}

		for (int i = 0; i < SLOT_COUNT; i++) {
			// 쌓여 있는 클릭을 전부 비운다. (쿨다운 중에 눌린 입력이 나중에 한꺼번에 전송되지 않도록)
			boolean pressed = false;
			while (KEYS[i].consumeClick()) {
				pressed = true;
			}

			if (pressed && cooldown == 0 && send(client, HotkeyConfig.get(i))) {
				cooldown = COOLDOWN_TICKS;
			}
		}
	}

	/** "/"로 시작하면 명령어로, 아니면 일반 채팅으로 보낸다. 보냈으면 true. */
	private static boolean send(Minecraft client, String message) {
		if (client.player == null || message == null) {
			return false; // 월드에 들어가 있지 않음
		}

		String text = message.strip();
		if (text.isEmpty()) {
			return false;
		}

		ClientPacketListener connection = client.player.connection;
		if (text.startsWith("/")) {
			String command = text.substring(1).strip(); // sendCommand 는 맨 앞 "/" 가 없는 문자열을 받는다
			if (command.isEmpty()) {
				return false;
			}
			connection.sendCommand(command);
		} else {
			connection.sendChat(text);
		}
		return true;
	}
}
