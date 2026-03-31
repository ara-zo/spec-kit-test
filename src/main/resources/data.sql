-- 기본 설정 (id=1 고정, 이미 존재하면 무시)
MERGE INTO settings (id, pomodoro_minutes, short_break_minutes, long_break_minutes, long_break_interval, auto_start_break, auto_start_pomodoro)
KEY (id)
VALUES (1, 25, 5, 15, 4, FALSE, FALSE);

-- 초기 뽀모도로 세션 (이미 존재하면 무시)
MERGE INTO pomodoro_session (id, current_mode, remaining_seconds, status, pomodoro_count, short_break_count, long_break_count, current_cycle_position)
KEY (id)
VALUES (1, 'POMODORO', 1500, 'IDLE', 0, 0, 0, 0);
