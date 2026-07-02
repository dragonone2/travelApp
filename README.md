# 여행일지 (Travel Diary)

타임라인 기록, 시간대별 사진, 자유 형식 일기를 한 번에 담을 수 있는 여행 다이어리 앱입니다.

- 프론트엔드: React + Vite (이 저장소)
- 백엔드: 별도 Spring Boot 프로젝트에서 구현 (기본 포트 `8080` 가정)

## 실행 방법

```bash
npm install
npm run dev
```

브라우저에서 `http://localhost:5173` 접속. `/api`, `/uploads` 요청은 `vite.config.js`의 프록시를 통해 `http://localhost:8080`(Spring Boot)으로 전달됩니다. 백엔드 포트가 다르면 `vite.config.js`의 `server.proxy` 값을 수정하세요.

## 프론트가 기대하는 API 스펙

Spring Boot 쪽에서 아래 엔드포인트를 구현하면 프론트 코드 수정 없이 바로 연동됩니다. (`src/api/client.js` 참고)

### Entry 객체

```json
{
  "id": "string",
  "date": "YYYY-MM-DD",
  "title": "string",
  "place": "string",
  "mood": "string",
  "content": "string",
  "coverPhoto": "/uploads/xxx.jpg 또는 절대 URL",
  "createdAt": "ISO datetime",
  "updatedAt": "ISO datetime",
  "timeline": [
    { "id": "string", "time": "HH:mm", "text": "string", "photo": "/uploads/xxx.jpg" }
  ]
}
```

### 엔드포인트

| Method | Path | 설명 |
| --- | --- | --- |
| GET | `/api/entries` | 전체 일기 목록 (날짜 최신순) |
| GET | `/api/entries/{id}` | 일기 단건 조회 |
| POST | `/api/entries` | 일기 생성 (body: 위 Entry 형식, id/createdAt/updatedAt 제외) |
| PUT | `/api/entries/{id}` | 일기 수정 (timeline은 통째로 교체) |
| DELETE | `/api/entries/{id}` | 일기 삭제 (204 응답) |
| POST | `/api/upload` (multipart, field명 `photo`) | 이미지 업로드, 응답: `{ "url": "/uploads/xxx.jpg" }` |
| GET | `/uploads/**` | 업로드된 이미지 정적 서빙 |

CORS 설정이 필요하면 개발 중에는 `http://localhost:5173`을 허용해주세요 (프록시를 쓰면 브라우저 입장에선 동일 출처라 필요 없을 수도 있습니다).

## 기능

- 날짜/제목/장소/기분과 자유 형식 일기 내용 작성
- 대표 사진 업로드
- 타임라인 항목 추가: 시간 + 내용 + 사진 (여러 개, 순서 변경/삭제 가능)
- 일기 목록, 상세보기, 수정, 삭제
