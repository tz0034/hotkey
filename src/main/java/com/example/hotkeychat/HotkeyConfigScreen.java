package com.example.hotkeychat;

import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.components.StringWidget;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;

/**
 * 인게임 설정 화면: 슬롯마다 "슬롯 N [현재 키]" 라벨과 채팅 내용 입력칸을 보여 준다.
 * 직접 그리는 코드(render)를 쓰지 않고 바닐라 위젯만 조립해서, 렌더링 API가 바뀌어도 영향이 적다.
 */
public class HotkeyConfigScreen extends Screen {
	private final Screen parent;
	private final EditBox[] boxes = new EditBox[HotkeyChatClient.SLOT_COUNT];

	public HotkeyConfigScreen(Screen parent) {
		super(Component.translatable("hotkeychat.config.title"));
		this.parent = parent;
	}

	@Override
	protected void init() {
		int count = HotkeyChatClient.SLOT_COUNT;
		int labelWidth = 130;
		int boxWidth = 190;
		int gap = 8;
		int left = (this.width - (labelWidth + gap + boxWidth)) / 2;
		int top = 40;
		int rowHeight = Math.max(20, Math.min(24, (this.height - 80) / count));

		// 제목: 글자 너비에 딱 맞는 위젯을 만들어 가운데에 직접 배치한다.
		// (StringWidget 의 alignCenter()/alignLeft() 는 26.4 에 없어서, 정렬 메서드에 의존하지 않는다)
		int titleWidth = this.font.width(this.title);
		this.addRenderableWidget(new StringWidget(
				(this.width - titleWidth) / 2, 14, titleWidth, this.font.lineHeight, this.title, this.font));

		for (int i = 0; i < count; i++) {
			int y = top + i * rowHeight;

			// 라벨: "슬롯 1 [Numpad 8]" (컨트롤 화면에서 바꾼 키가 여기에 표시된다)
			Component label = Component.translatable("hotkeychat.config.slot", i + 1)
					.append(Component.literal(" ["))
					.append(HotkeyChatClient.getKey(i).getTranslatedKeyMessage())
					.append(Component.literal("]"));
			this.addRenderableWidget(new StringWidget(
					left, y + (20 - this.font.lineHeight) / 2, this.font.width(label), this.font.lineHeight,
					label, this.font));

			// 입력칸: 채팅 한 줄은 최대 256자
			EditBox box = new EditBox(this.font, left + labelWidth + gap, y, boxWidth, 20,
					Component.translatable("hotkeychat.config.message"));
			box.setMaxLength(256);
			box.setHint(Component.translatable("hotkeychat.config.hint"));
			box.setValue(HotkeyConfig.get(i));
			boxes[i] = box;
			this.addRenderableWidget(box);
		}

		int buttonY = this.height - 28;
		this.addRenderableWidget(Button.builder(
				Component.translatable("hotkeychat.config.reset"), button -> resetBoxes())
				.bounds(this.width / 2 - 155, buttonY, 150, 20).build());
		this.addRenderableWidget(Button.builder(
				CommonComponents.GUI_DONE, button -> this.onClose())
				.bounds(this.width / 2 + 5, buttonY, 150, 20).build());
	}

	/** 입력칸을 기본값으로 되돌린다. (저장은 '완료'/ESC 를 누를 때 된다) */
	private void resetBoxes() {
		for (int i = 0; i < boxes.length; i++) {
			boxes[i].setValue(HotkeyConfig.defaultValue(i));
		}
	}

	/** '완료' 버튼이나 ESC 로 닫을 때 입력값을 저장하고 이전 화면(Mod Menu)으로 돌아간다. */
	@Override
	public void onClose() {
		for (int i = 0; i < boxes.length; i++) {
			HotkeyConfig.set(i, boxes[i].getValue());
		}
		HotkeyConfig.save();
		this.minecraft.gui.setScreen(this.parent);
	}
}
