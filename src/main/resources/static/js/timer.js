// === 상태 ===
let state = window.__SESSION__ || {};
let settings = window.__SETTINGS__ || {};
let timerInterval = null;
let syncInterval = null;

// === DOM ===
const timerText = document.getElementById('timerText');
const startStopBtn = document.getElementById('startStopBtn');
const resetBtn = document.getElementById('resetBtn');
const pomodoroCounter = document.getElementById('pomodoroCounter');
const shortBreakCounter = document.getElementById('shortBreakCounter');
const longBreakCounter = document.getElementById('longBreakCounter');
const toast = document.getElementById('toast');
const progressCircle = document.querySelector('.progress-ring__circle');
const modeTabs = document.querySelectorAll('.mode-tab');

// === 프로그래스바 초기화 ===
const RADIUS = 90;
const CIRCUMFERENCE = 2 * Math.PI * RADIUS;
progressCircle.style.strokeDasharray = CIRCUMFERENCE;

// === 포맷 ===
function formatTime(seconds) {
    const m = Math.floor(seconds / 60);
    const s = seconds % 60;
    return String(m).padStart(2, '0') + ':' + String(s).padStart(2, '0');
}

function getModeLabel(mode) {
    switch (mode) {
        case 'POMODORO': return '뽀모도로';
        case 'SHORT_BREAK': return '짧은 휴식';
        case 'LONG_BREAK': return '긴 휴식';
        default: return mode;
    }
}

// === UI 업데이트 ===
function updateDisplay() {
    timerText.textContent = formatTime(state.remainingSeconds);
    document.title = formatTime(state.remainingSeconds) + ' - ' + getModeLabel(state.currentMode);

    // 프로그래스바
    const total = state.totalSeconds || 1;
    const elapsed = total - state.remainingSeconds;
    const offset = (elapsed / total) * CIRCUMFERENCE;
    progressCircle.style.strokeDashoffset = -offset;

    // 버튼
    startStopBtn.textContent = state.status === 'RUNNING' ? 'STOP' : 'START';

    // 모드 탭
    modeTabs.forEach(tab => {
        tab.classList.toggle('active', tab.dataset.mode === state.currentMode);
    });

    // 카운터
    pomodoroCounter.textContent = '뽀모도로 (' + state.pomodoroCount + ')';
    shortBreakCounter.textContent = '짧은 휴식 (' + state.shortBreakCount + ')';
    longBreakCounter.textContent = '긴 휴식 (' + state.longBreakCount + ')';

    // 모드별 색상
    document.body.className = '';
    document.body.classList.add('mode-' + state.currentMode.toLowerCase().replace('_', '-'));
}

// === 토스트 알림 ===
function showToast(message) {
    toast.textContent = message;
    toast.classList.add('show');
    setTimeout(() => toast.classList.remove('show'), 3000);
}

// === API 호출 ===
async function api(path, method, body) {
    const options = { method, headers: { 'Content-Type': 'application/json' } };
    if (body) options.body = JSON.stringify(body);
    const res = await fetch('/api/v1/sessions/' + path, options);
    if (!res.ok) throw new Error('API 오류: ' + res.status);
    return res.json();
}

// === 타이머 로직 ===
function startTimer() {
    if (timerInterval) return;
    timerInterval = setInterval(() => {
        if (state.remainingSeconds <= 0) {
            clearInterval(timerInterval);
            timerInterval = null;
            completeSession();
            return;
        }
        state.remainingSeconds--;
        updateDisplay();
    }, 1000);

    // 10초마다 서버 동기화
    syncInterval = setInterval(() => {
        api('sync', 'POST', { remainingSeconds: state.remainingSeconds }).catch(() => {});
    }, 10000);
}

function stopTimer() {
    clearInterval(timerInterval);
    clearInterval(syncInterval);
    timerInterval = null;
    syncInterval = null;
}

async function completeSession() {
    stopTimer();
    try {
        const data = await api('complete', 'POST');
        state = data;
        if (data.notification) {
            showToast(data.notification.message);
        }
        updateDisplay();

        // 취소선 작업 UI 업데이트
        if (data.strikethroughTask) {
            loadTasks();
        }

        // 완료 작업 요약 모달 표시
        if (data.completedTasksSummary) {
            showCompletedTasksModal(data.completedTasksSummary);
            loadTasks();
        }

        // 자동 시작 처리
        const isBreak = state.currentMode === 'SHORT_BREAK' || state.currentMode === 'LONG_BREAK';
        const shouldAutoStart = (isBreak && state.autoStartBreak) || (!isBreak && state.autoStartPomodoro);
        if (shouldAutoStart) {
            const startData = await api('start', 'POST');
            state = startData;
            updateDisplay();
            startTimer();
        }
    } catch (e) {
        console.error('세션 완료 오류:', e);
    }
}

// === 이벤트 ===
startStopBtn.addEventListener('click', async () => {
    try {
        if (state.status === 'RUNNING') {
            const data = await api('pause', 'POST');
            state = data;
            stopTimer();
        } else {
            const data = await api('start', 'POST');
            state = data;
            startTimer();
        }
        updateDisplay();
    } catch (e) {
        console.error('타이머 제어 오류:', e);
    }
});

resetBtn.addEventListener('click', async () => {
    stopTimer();
    try {
        const data = await api('reset', 'POST');
        state = data;
        updateDisplay();
        showToast('세션이 초기화되었습니다');
    } catch (e) {
        console.error('세션 리셋 오류:', e);
    }
});

// === 작업 관리 ===
const taskList = document.getElementById('taskList');
const taskCount = document.getElementById('taskCount');
const addTaskBtn = document.getElementById('addTaskBtn');
const clearCompletedBtn = document.getElementById('clearCompletedBtn');

async function loadTasks() {
    try {
        const res = await fetch('/api/v1/tasks');
        const tasks = await res.json();
        renderTasks(tasks);
    } catch (e) {
        console.error('작업 로드 오류:', e);
    }
}

function renderTasks(tasks) {
    taskList.innerHTML = '';
    taskCount.textContent = tasks.length;
    tasks.forEach(task => {
        const li = document.createElement('li');
        let classes = 'task-item';
        if (task.completed) classes += ' completed';
        if (task.strikethrough) classes += ' strikethrough';
        li.className = classes;
        li.innerHTML =
            '<input type="checkbox" class="task-checkbox" data-id="' + task.id + '"' + (task.completed ? ' checked' : '') + '>' +
            '<span class="task-name" data-id="' + task.id + '" data-strikethrough="' + task.strikethrough + '">' + escapeHtml(task.name) + '</span>' +
            '<button class="task-delete" data-id="' + task.id + '">✕</button>';
        taskList.appendChild(li);
    });
}

function escapeHtml(text) {
    const div = document.createElement('div');
    div.textContent = text;
    return div.innerHTML;
}

addTaskBtn.addEventListener('click', async () => {
    const name = prompt('작업명을 입력하세요:');
    if (!name || !name.trim()) return;
    try {
        const res = await fetch('/api/v1/tasks', {
            method: 'POST',
            headers: { 'Content-Type': 'application/json' },
            body: JSON.stringify({ name: name.trim() })
        });
        if (res.ok) loadTasks();
    } catch (e) {
        console.error('작업 추가 오류:', e);
    }
});

taskList.addEventListener('change', async (e) => {
    if (e.target.classList.contains('task-checkbox')) {
        const id = e.target.dataset.id;
        try {
            await fetch('/api/v1/tasks/' + id + '/toggle', { method: 'PATCH' });
            loadTasks();
        } catch (e2) {
            console.error('작업 토글 오류:', e2);
        }
    }
});

taskList.addEventListener('click', async (e) => {
    if (e.target.classList.contains('task-delete')) {
        const id = e.target.dataset.id;
        try {
            await fetch('/api/v1/tasks/' + id, { method: 'DELETE' });
            loadTasks();
        } catch (e2) {
            console.error('작업 삭제 오류:', e2);
        }
    }
});

// 취소선 작업 클릭 시 토글
taskList.addEventListener('click', async (e) => {
    const taskName = e.target.closest('.task-name');
    if (taskName && taskName.dataset.strikethrough === 'true') {
        const id = taskName.dataset.id;
        try {
            await fetch('/api/v1/tasks/' + id + '/strikethrough', { method: 'PATCH' });
            loadTasks();
        } catch (e2) {
            console.error('취소선 토글 오류:', e2);
        }
    }
});

// === 완료 작업 요약 모달 ===
function showCompletedTasksModal(summary) {
    const modal = document.getElementById('completedTasksOverlay');
    const list = document.getElementById('completedTasksList');
    const summaryText = document.getElementById('completedTasksSummaryText');

    summaryText.textContent = summary.totalCompleted + '개 작업 완료 · 뽀모도로 ' + summary.pomodoroCount + '회';
    list.innerHTML = '';
    summary.deletedTasks.forEach(task => {
        const li = document.createElement('li');
        li.textContent = task.name;
        list.appendChild(li);
    });

    modal.classList.add('show');
}

function closeCompletedTasksModal() {
    document.getElementById('completedTasksOverlay').classList.remove('show');
}

clearCompletedBtn.addEventListener('click', async () => {
    try {
        await fetch('/api/v1/tasks/completed', { method: 'DELETE' });
        loadTasks();
    } catch (e) {
        console.error('완료 작업 삭제 오류:', e);
    }
});

// === 설정 ===
const settingsBtn = document.getElementById('settingsBtn');
const settingsOverlay = document.getElementById('settingsOverlay');
const settingsCloseBtn = document.getElementById('settingsCloseBtn');
const settingsForm = document.getElementById('settingsForm');

settingsBtn.addEventListener('click', async () => {
    try {
        const res = await fetch('/api/v1/settings');
        const s = await res.json();
        document.getElementById('settingPomodoro').value = s.pomodoroMinutes;
        document.getElementById('settingShortBreak').value = s.shortBreakMinutes;
        document.getElementById('settingLongBreak').value = s.longBreakMinutes;
        document.getElementById('settingInterval').value = s.longBreakInterval;
        document.getElementById('settingAutoBreak').checked = s.autoStartBreak;
        document.getElementById('settingAutoPomodoro').checked = s.autoStartPomodoro;
        settingsOverlay.classList.add('show');
    } catch (e) {
        console.error('설정 로드 오류:', e);
    }
});

settingsCloseBtn.addEventListener('click', () => {
    settingsOverlay.classList.remove('show');
});

settingsForm.addEventListener('submit', async (e) => {
    e.preventDefault();
    const body = {
        pomodoroMinutes: parseInt(document.getElementById('settingPomodoro').value),
        shortBreakMinutes: parseInt(document.getElementById('settingShortBreak').value),
        longBreakMinutes: parseInt(document.getElementById('settingLongBreak').value),
        longBreakInterval: parseInt(document.getElementById('settingInterval').value),
        autoStartBreak: document.getElementById('settingAutoBreak').checked,
        autoStartPomodoro: document.getElementById('settingAutoPomodoro').checked
    };
    try {
        const res = await fetch('/api/v1/settings', {
            method: 'PUT',
            headers: { 'Content-Type': 'application/json' },
            body: JSON.stringify(body)
        });
        if (res.ok) {
            settings = await res.json();
            settingsOverlay.classList.remove('show');
            showToast('설정이 저장되었습니다');
        }
    } catch (e2) {
        console.error('설정 저장 오류:', e2);
    }
});

// === 완료 작업 모달 이벤트 ===
document.getElementById('completedTasksCloseBtn').addEventListener('click', closeCompletedTasksModal);
document.getElementById('completedTasksOverlay').addEventListener('click', (e) => {
    if (e.target === e.currentTarget) closeCompletedTasksModal();
});

// === 초기화 ===
updateDisplay();
loadTasks();

// RUNNING 상태로 페이지 로드 시 타이머 재개
if (state.status === 'RUNNING') {
    startTimer();
}
