# nyangmeong-tutor

냥멍케어 팀용 코드 튜터입니다. AI가 짠 우리 코드를 다시 파악하려고 만들었습니다. `/tutor`를 실행하고 도메인별 큰 기능을 고르면, 실제 코드 줄을 잘라 만든 박스를 호출 순서대로 이은 "코드 체인"이 옆 패널에 뜹니다. 박스를 하나씩 읽고, 마지막에 3문제(면접형 2개: 요청 흐름·책임 나누기·실패 처리·설계 이유, 줄 찾기 1개, 순서는 무작위)를 풀고, 면접형은 모범 답안을 받습니다. 마무리 요약 뒤에는 예상 면접 질문 목록(축별 한 줄 답)이 붙고, '더'라고 하면 그 목록에서 3문제를 더 풉니다(0.5.2~). 설명은 개발 용어로 하고, 따로 물으면 답변에 코드를 인용합니다(0.6.1~). 데스크톱 앱(Claude Code 2.1.334)에서도 패널이 그려지고, `/tutor-panel` 답에 패널이 마지막으로 받은 표면·칸 수가 붙습니다(0.6.2~). 코드는 고치지 않습니다.

- 스킬: `skills/tutor/SKILL.md`, 기능 지도: `skills/tutor/references/feature-map.md`
- 패널(mod): `hooks/register.tsx`. 도구 `tutor_chain`, `tutor_focus`와 명령 `/tutor-panel`(패널 다시 열기)을 등록합니다.
- 패널 모양(0.6.0~): 흐름도의 노드가 큰 흐름 단계입니다. 저장소(레인)마다 열을 두고, 단계 사이 화살표에는 다음 단계의 `io.head`(HTTP 메서드·경로, SQL)를 적습니다. 같은 저장소 안 호출(`call`)은 `ƒ 함수` 로 적고 `ƒ 함수 호출` 범례가 붙습니다. 노드를 누르거나 위쪽 [◀ 이전]/[다음 ▶](p/n)으로 단계를 옮기고, [배치](l)로 두 배치를 바꿉니다. 아코디언(기본)은 지금 단계 노드 바로 아래에 설명·갈림길 → 가운데 층(`Input`·`Body`·`Output`·`Error`, Body·Output은 펴서 줄마다) → 그 단계 박스 코드를 펼칩니다. 좌우는 왼쪽에 계단식 흐름도, 오른쪽에 같은 내용입니다. 0.5.2까지의 세로 레일·접기, 흐름도/단계 두 화면, `◀ 응답` 화살표는 없앴습니다.
- 설치: 세 저장소의 `.claude/settings.json`은 켜기만 하고 내려받지 않습니다. 쓰려는 저장소(frontend, backend, ai)마다 한 번 설치합니다.
  - VS Code: `/plugins` → Marketplaces 탭에서 `nyangmeong-backend` 새로 고침 → Plugins 탭에서 `nyangmeong-tutor` Install → "Install for this project"
  - Claude 데스크톱 앱: 입력창 옆 + → Plugins → 마켓플레이스가 없으면 Add marketplace에 `kkori-lab/nyangmeong-backend` → Add plugin에서 `nyangmeong-tutor`
  - 터미널: `claude plugin marketplace update nyangmeong-backend` 후 `claude plugin install nyangmeong-tutor@nyangmeong-backend --scope project`
- 실행: `/nyangmeong-tutor:tutor` (기능 이름을 붙이면 메뉴 없이 시작: `/nyangmeong-tutor:tutor 화면 이동 안내`). 패널을 닫았으면 `/tutor-panel`.
- 업데이트: `/nyangmeong-tutor:tutor`를 실행할 때마다 backend develop의 튜터와 설치본을 비교해 다르면 자동으로 최신화하고 최신 스킬로 진행합니다. 패널 화면(hooks)이 바뀐 경우에는 `/reload-plugins`를 한 번 실행해야 새 패널이 적용됩니다. 고쳐서 올릴 때는 `.claude-plugin/plugin.json`의 version도 올립니다.
- 세 저장소가 같은 상위 폴더에 나란히 있어야 프론트 → 백엔드 → DB 체인이 이어집니다.
