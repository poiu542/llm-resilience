#!/bin/bash
OUT="load-test/metrics.csv"
echo "elapsed,cpu,mem_mb,pool_size,active,queued,completed" > $OUT

PID=$(jps -l | grep LlmResilienceApplication | awk '{print $1}')
if [ -z "$PID" ]; then
    echo "Spring Boot 프로세스를 찾을 수 없습니다"
    exit 1
fi

metric() {
    curl -s "http://localhost:8080/actuator/metrics/$1?tag=name:llmTaskExecutor" \
      | sed -n 's/.*"value":\([0-9.E-]*\).*/\1/p'
}

echo "모니터링 시작 (PID: $PID) → $OUT"
START=$(date +%s)

for i in $(seq 1 140); do
    ELAPSED=$(( $(date +%s) - START ))

    STATS=$(ps -p $PID -o %cpu=,rss=)
    CPU=$(echo $STATS | awk '{print $1}')
    MEM=$(echo $STATS | awk '{print int($2/1024)}')

    POOL=$(metric executor.pool.size)
    ACTIVE=$(metric executor.active)
    QUEUED=$(metric executor.queued)
    DONE=$(metric executor.completed)

    echo "$ELAPSED,$CPU,$MEM,$POOL,$ACTIVE,$QUEUED,$DONE" >> $OUT
    sleep 1
done

echo "완료"