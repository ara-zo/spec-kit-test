CREATE TABLE IF NOT EXISTS settings (
    id              BIGINT PRIMARY KEY,
    pomodoro_minutes    INT NOT NULL DEFAULT 25,
    short_break_minutes INT NOT NULL DEFAULT 5,
    long_break_minutes  INT NOT NULL DEFAULT 15,
    long_break_interval INT NOT NULL DEFAULT 4,
    auto_start_break    BOOLEAN NOT NULL DEFAULT FALSE,
    auto_start_pomodoro BOOLEAN NOT NULL DEFAULT FALSE
);

CREATE TABLE IF NOT EXISTS pomodoro_session (
    id                      BIGINT AUTO_INCREMENT PRIMARY KEY,
    current_mode            VARCHAR(20) NOT NULL DEFAULT 'POMODORO',
    remaining_seconds       INT NOT NULL DEFAULT 1500,
    status                  VARCHAR(20) NOT NULL DEFAULT 'IDLE',
    pomodoro_count          INT NOT NULL DEFAULT 0,
    short_break_count       INT NOT NULL DEFAULT 0,
    long_break_count        INT NOT NULL DEFAULT 0,
    current_cycle_position  INT NOT NULL DEFAULT 0
);

CREATE TABLE IF NOT EXISTS session_history (
    id              BIGINT AUTO_INCREMENT PRIMARY KEY,
    mode            VARCHAR(20) NOT NULL,
    duration_minutes INT NOT NULL,
    started_at      TIMESTAMP NOT NULL,
    completed_at    TIMESTAMP NOT NULL
);

CREATE INDEX IF NOT EXISTS idx_session_history_completed_at ON session_history(completed_at);

CREATE TABLE IF NOT EXISTS task (
    id              BIGINT AUTO_INCREMENT PRIMARY KEY,
    name            VARCHAR(255) NOT NULL,
    completed       BOOLEAN NOT NULL DEFAULT FALSE,
    strikethrough   BOOLEAN NOT NULL DEFAULT FALSE,
    display_order   INT NOT NULL,
    created_at      TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX IF NOT EXISTS idx_task_display_order ON task(display_order);
