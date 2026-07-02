# 사진 AI 분석 기능 - 프론트엔드 반영 가이드

백엔드에 사진 분석용 엔드포인트가 추가되었습니다. 아래 스펙대로 프론트(React + Vite)에서 호출부만 추가하면 됩니다. 기존 엔드포인트(목록/단건/생성/수정/삭제/업로드)는 변경 없음.

## 추가된 엔드포인트

```
POST /api/entries/{id}/photo-analysis
Content-Type: application/json
```

### 요청 바디

| 필드 | 타입 | 필수 | 설명 |
| --- | --- | --- | --- |
| photoUrl | string | 필수 | 분석할 사진 URL. 업로드 응답으로 받은 `/uploads/xxx.jpg` 형식만 허용 (coverPhoto 또는 timeline item의 photo 값) |
| prompt | string | 선택 | AI에게 전달할 분석 요청 문구. 생략 시 서버 기본 프롬프트("이 사진에 무엇이 담겨 있는지 한국어로 간단히 설명해줘.") 사용 |

```json
{
  "photoUrl": "/uploads/8f3a1c2e.jpg",
  "prompt": "이 사진에서 위험 요소가 있는지 알려줘"
}
```

### 응답

```json
{
  "photoUrl": "/uploads/8f3a1c2e.jpg",
  "analysis": "AI 사진 분석 기능은 아직 연동되지 않았습니다."
}
```

> 현재 백엔드는 실제 AI(Vision) API 연동 전 단계라 `analysis` 필드에 고정 안내 문구가 내려옵니다. 실제 AI 응답 텍스트로 바뀌는 시점에도 응답 스펙(필드명/타입)은 동일하게 유지될 예정이므로, 지금 프론트를 이 스펙대로 붙여두면 이후 AI가 연동돼도 프론트 수정이 필요 없습니다.

- 상태 코드: `200`
- 에러:
  - `id`에 해당하는 일기가 없으면 `404` + `{ "error": "일기를 찾을 수 없습니다." }`
  - `photoUrl` 누락/공백이면 `400` + `{ "error": "photoUrl은 필수입니다." }`
  - `photoUrl`이 `/uploads/`로 시작하지 않으면 `400` + `{ "error": "업로드된 사진의 URL만 분석할 수 있습니다." }`
  - 실제 파일이 없으면(삭제되었거나 잘못된 파일명) `404` + `{ "error": "사진 파일을 찾을 수 없습니다." }`

## 프론트 반영 포인트

1. **API 클라이언트 함수 추가** (기존 `entries` API 모듈에 함께 두는 것을 권장)

   ```js
   // api/entries.js (예시 - 실제 파일 위치는 프로젝트 구조에 맞게)
   export async function analyzePhoto(entryId, photoUrl, prompt) {
     const res = await fetch(`/api/entries/${entryId}/photo-analysis`, {
       method: 'POST',
       headers: { 'Content-Type': 'application/json' },
       body: JSON.stringify({ photoUrl, prompt }),
     });
     if (!res.ok) {
       const err = await res.json().catch(() => ({}));
       throw new Error(err.error || '사진 분석에 실패했습니다.');
     }
     return res.json(); // { photoUrl, analysis }
   }
   ```

2. **호출 시점/UI**: 대표 사진(coverPhoto) 또는 타임라인 사진 각각에 "AI로 분석" 같은 버튼을 붙이고, 클릭 시 해당 사진의 `photo`/`coverPhoto` 값(이미 `/uploads/...` 형태로 저장돼 있음)을 그대로 `photoUrl`로 넘기면 됩니다. 새 업로드 직후에도 업로드 응답의 `url` 필드를 그대로 사용 가능.

3. **로딩/에러 처리**: 분석 요청은 실제 AI 연동 후 응답 지연이 커질 수 있으므로, 버튼에 로딩 상태를 두고 에러 발생 시 위 에러 메시지를 그대로 사용자에게 노출하는 방식을 권장합니다.

4. **결과 표시**: `analysis` 문자열을 사진 옆/아래 텍스트 영역에 표시. 현재는 고정 문구가 오므로 UI 동작 확인용으로만 쓰고, 실제 AI 연동 완료 시 별도 프론트 수정 없이 자연스럽게 실제 분석 내용으로 교체됩니다.

## 참고

- 이 기능은 기존 Entry 데이터 모델을 바꾸지 않습니다. `analysis` 결과를 DB에 별도로 저장하지 않으므로, 화면에서 새로고침하면 결과가 사라집니다. 결과를 영구 보관하려면(예: 일기에 AI 코멘트로 남기기) 추가 논의가 필요합니다.
