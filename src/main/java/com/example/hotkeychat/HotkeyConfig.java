package com.example.hotkeychat;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * 슬롯별 채팅 내용을 config/hotkeychat.json 에 저장/불러오기 한다.
 * 한글이 깨지지 않도록 항상 UTF-8 로 읽고 쓴다.
 */
public final class HotkeyConfig {
	private static final Gson GSON = new GsonBuilder().setPrettyPrinting().disableHtmlEscaping().create();
	private static final Path FILE = FabricLoader.getInstance().getConfigDir()
			.resolve(HotkeyChatClient.MOD_ID + ".json");

	/** 처음 설치했을 때 채워 둘 기본 문구 (1번, 2번 슬롯). */
	private static final String[] DEFAULTS = {"/밥", "/버프"};

	private static final String[] messages = new String[HotkeyChatClient.SLOT_COUNT];

	/** JSON 파일 모양: { "messages": ["/밥", "/버프", "", ...] } */
	private static final class Data {
		String[] messages;
	}

	private HotkeyConfig() {
	}

	public static String defaultValue(int slot) {
		return slot < DEFAULTS.length ? DEFAULTS[slot] : "";
	}

	public static String get(int slot) {
		return messages[slot];
	}

	public static void set(int slot, String value) {
		messages[slot] = value == null ? "" : value;
	}

	public static void resetToDefaults() {
		for (int i = 0; i < messages.length; i++) {
			messages[i] = defaultValue(i);
		}
	}

	public static void load() {
		resetToDefaults();

		if (!Files.exists(FILE)) {
			save(); // 첫 실행: 기본값으로 파일 생성
			return;
		}

		try {
			Data data = GSON.fromJson(Files.readString(FILE, StandardCharsets.UTF_8), Data.class);
			if (data != null && data.messages != null) {
				for (int i = 0; i < messages.length && i < data.messages.length; i++) {
					messages[i] = data.messages[i] == null ? "" : data.messages[i];
				}
			}
		} catch (IOException | RuntimeException e) {
			// 파일이 깨졌으면 기본값으로 계속 진행한다.
			HotkeyChatClient.LOGGER.warn("설정 파일을 읽지 못해 기본값을 사용합니다: {}", FILE, e);
		}
	}

	public static void save() {
		Data data = new Data();
		data.messages = messages.clone();

		try {
			Files.createDirectories(FILE.getParent());
			Files.writeString(FILE, GSON.toJson(data), StandardCharsets.UTF_8);
		} catch (IOException e) {
			HotkeyChatClient.LOGGER.error("설정 파일을 저장하지 못했습니다: {}", FILE, e);
		}
	}
}
