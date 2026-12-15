import http from 'k6/http';
import { check } from 'k6';
import { Counter } from 'k6/metrics';

const ok  = new Counter('resp_200');
const tmr = new Counter('resp_429');

export const options = {
    scenarios: {
        // 1단계: 정상 — 분당 30건 (임계값 40 미만)
        normal: {
            executor: 'constant-arrival-rate',
            rate: 30, timeUnit: '1m', duration: '30s',
            preAllocatedVUs: 10,
            startTime: '0s',
            tags: { phase: '1_normal' },
        },
        // 2단계: 급증 — 분당 180건 (임계값 초과)
        surge: {
            executor: 'constant-arrival-rate',
            rate: 180, timeUnit: '1m', duration: '30s',
            preAllocatedVUs: 50,
            startTime: '32s',
            tags: { phase: '2_surge' },
        },
        // 3단계: 회복 — 윈도우가 비워진 후 재시도
        recovery: {
            executor: 'constant-arrival-rate',
            rate: 30, timeUnit: '1m', duration: '30s',
            preAllocatedVUs: 10,
            startTime: '125s',
            tags: { phase: '3_recovery' },
        },
    },
};

export default function () {
    const res = http.post(
        'http://localhost:8080/api/consultations',
        JSON.stringify({ userId: `user-${__VU}`, message: '안녕' }),
        { headers: { 'Content-Type': 'application/json' }, timeout: '30s' }
    );

    if (res.status === 200) ok.add(1);
    if (res.status === 429) tmr.add(1);

    check(res, {
        '200 또는 429만 반환': (r) => r.status === 200 || r.status === 429,
        '429 응답에 retryAfter 포함': (r) => {
            if (r.status !== 429) return true;
            try { return JSON.parse(r.body).retryAfter === 60; }
            catch { return false; }
        },
    });
}