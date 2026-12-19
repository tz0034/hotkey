# Hotkey Chat (Minecraft 26.4 / Fabric)

단축키를 누르면 지정한 채팅/명령어를 보내 주는 클라이언트 모드.
채팅 내용은 Mod Menu → Hotkey Chat → 설정 에서 인게임으로 바꿀 수 있습니다.

기본값: 넘패드 8 → `/밥`, 넘패드 9 → `/버프`
키 변경: 옵션 → 조작 → 키 설정 → "핫키 채팅" 카테고리

## 빌드
요구: JDK 25

1. Gradle 래퍼가 없다면(래퍼 jar/스크립트는 이 폴더에 포함되어 있지 않음):
   `gradle wrapper --gradle-version 9.8.0`  (또는 https://fabricmc.net/develop/template 에서 받은 gradlew, gradlew.bat, gradle/wrapper/gradle-wrapper.jar 복사)
2. 개발용 실행: `./gradlew runClient`
3. 배포용 jar: `./gradlew build` → `build/libs/hotkeychat-1.0.0.jar`

설정 파일: `<게임폴더>/config/hotkeychat.json` (UTF-8)
