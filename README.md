# Hotkey Chat (Minecraft 26.4 / Fabric)

단축키를 누르면 지정한 채팅/명령어를 보내 주는 클라이언트 모드.

Mod Menu(https://modrinth.com/mod/modmenu) 를 사용하지 않을 시 <게임폴더>/config/hotkeychat.json 에서 입력 내용을 변경할 수 있습니다.

기본값: 넘패드 8 → `/밥`, 넘패드 9 → `/버프`

## 빌드
요구: JDK 25

Gradle 래퍼가 없다면(래퍼 jar/스크립트는 이 폴더에 포함되어 있지 않음):
`gradle wrapper --gradle-version 9.8.0`  (또는 https://fabricmc.net/develop/template 에서 받은 gradlew, gradlew.bat, gradle/wrapper/gradle-wrapper.jar 복사)
`./gradlew build` → `build/libs/hotkeychat-1.0.0.jar`
