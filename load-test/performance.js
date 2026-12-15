import http from 'k6/http';
import { check } from 'k6';

export const options = {
    stages: [
        { duration: '30s', target: 10 },   // 1단계: 10명
        { duration: '30s', target: 30 },   // 2단계: 30명
        { duration: '30s', target: 50 },   // 3단계: 50명
        { duration: '30s', target: 100 },  // 4단계: 100명
        { duration: '10s', target: 0 },    // 종료
    ],
    thresholds: {
        http_req_duration: ['p(95)<5000'],  // 비기능 요구사항: 5초
        http_req_failed: ['rate<0.1'],      // 오류율 10% 미만
    },
};

export default function () {
    const payload = JSON.stringify({
        userId: `user-${__VU}`,   // 가상 사용자별 고유 ID
        message: '안녕',           // 토큰 최소화
    });

    const params = {
        headers: { 'Content-Type': 'application/json' },
        timeout: '30s',
    };

    const res = http.post(
        'http://localhost:8080/api/consultations',
        payload,
        params
    );

    check(res, {
        '200 응답': (r) => r.status === 200,
        '5초 이내': (r) => r.timings.duration < 5000,
        '재시도 없음': (r) => {
            try { return JSON.parse(r.body).retryCount === 0; }
            catch { return false; }
        },
    });
}