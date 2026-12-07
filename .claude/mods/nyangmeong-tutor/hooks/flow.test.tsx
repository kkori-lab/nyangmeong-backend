import { expect, mock, test } from 'claude-code/testing'

const PANE = {
  plugin: 'nyangmeong-tutor',
  component: 'Pane',
  requestId: 'nyangmeong-tutor',
  props: {
    title: '튜터 · 코드 체인',
    isFocused: false,
    bodyColumns: 80,
    placement: 'dock',
    scroll: { offset: 0, bodyRows: 60 },
    view: {},
  },
} as const

const BOXES = [
  { title: '누름', file: '/a.js', lane: 'front', ranges: [[1, 2]], marks: [1] },
  { title: '요청', file: '/b.js', lane: 'front', ranges: [[1, 2]], arrow: 'POST /api/logs' },
  { title: '받음', file: '/c.java', lane: 'back', ranges: [[1, 2]] },
  { title: '검사', file: '/d.java', lane: 'back', ranges: [[1, 2]], arrow: 'insertLog(log)' },
  { title: '저장', file: '/e.xml', lane: 'db', ranges: [[1, 2]] },
]
const STAGES = [
  { name: '화면 입력', lane: 'front', boxes: [0] },
  { name: 'API 요청', lane: 'front', boxes: [1] },
  { name: '서버 검사', lane: 'back', boxes: [2, 3], io: { kind: 'http', head: 'POST /api/logs', body: '{"petSn":3}' } },
  { name: 'DB 저장', lane: 'db', boxes: [4] },
]

function setup(on: any, slowPath?: string, clock?: { sleep: (ms: number) => Promise<void> }) {
  const ctl = { isSlow: false }
  on('command.register', () => ({ value: { command: 'tutor-panel' } }))
  on('tool.register', (_: any, e: any) => ({ value: { tool: 'mcp__nyangmeong-tutor__' + e.name } }))
  on('ui.open', () => ({ value: { isPlaced: true } }))
  on('session.start', (_: any, e: any) => ({ cwd: e.cwd }))
  on('fs.read', async (_: any, e: any) => {
    // A slow file finishes after the reads that started later
    if (ctl.isSlow && e.path === slowPath && clock) await clock.sleep(50)
    return { value: 'content of ' + e.path + '\nsecond' }
  })
  on('ui.toast', () => ({ value: undefined }))
  on('ui.scroll', () => ({}) as any)
  return ctl
}

async function texts($: any, pane: any = PANE) {
  const ui = await $.ui.mount({ ...pane, surface: 'terminal' })
  const all = (await ui.findAll({ type: 'Text' })).map((t: any) => t.text ?? '')
  await ui.unmount()
  return all
}

test('체인을 그리면 흐름도 노드가 단계여야 하고 글자 요약은 그대로여야 한다', async ($, on) => {
  // Arrange
  setup(on)
  await $.session.start({ cwd: '/', surface: 'terminal', isInteractive: true })

  // Act
  const res: any = await $.tool.call({ tool: 'mcp__nyangmeong-tutor__tutor_chain', feature: '저장', boxes: BOXES, stages: STAGES })
  const ui = await $.ui.mount({ ...PANE, surface: 'terminal' })

  // Assert
  expect(String(res.result)).toContain('전체 흐름:\n  프론트 → 백엔드: POST /api/logs\n  백엔드 → DB: insertLog(log)\n  DB → 프론트: 응답')
  expect((await ui.find({ type: 'Text', text: /프론트 +백엔드 +DB/ }))?.text).toBeTruthy()
  expect(await ui.find({ type: 'Text', text: /AI 서버/ })).toBeFalsy()
  expect((await ui.find({ type: 'Button', key: 'stage-0' } as any))?.text).toContain('┃1. 화면 입력')
  expect((await ui.find({ type: 'Button', key: 'stage-3' } as any))?.text).toContain('│4. DB 저장')
  expect((await ui.find({ type: 'Button', key: 'stage-2' } as any))?.text).toContain('c.java · d.java')
  expect(await ui.find({ type: 'Button', key: 'stage-4' } as any)).toBeFalsy()
  expect(await ui.find({ type: 'Text', text: /응답/ })).toBeFalsy()
  expect(await ui.find({ type: 'Button', key: 'tutor-flow-open' } as any)).toBeFalsy()
  expect(await ui.find({ type: 'Button', key: 'tutor-rail-fold' } as any)).toBeFalsy()
  await ui.unmount()
})

test('단계 사이 화살표에는 다음 단계의 io.head만 보여야 한다', async ($, on) => {
  // Arrange
  setup(on)
  await $.session.start({ cwd: '/', surface: 'terminal', isInteractive: true })

  // Act
  await $.tool.call({ tool: 'mcp__nyangmeong-tutor__tutor_chain', feature: '저장', boxes: BOXES, stages: STAGES })
  const all = await texts($)

  // Assert
  expect(all.some(t => /│ POST \/api\/logs/.test(t))).toBe(true)
  expect(all.some(t => /╰─+╮/.test(t))).toBe(true)
  expect(all.some(t => /insertLog/.test(t))).toBe(false)
  expect(all.some(t => /ƒ 함수 호출/.test(t))).toBe(false)
})

test('같은 저장소 안 호출(call) 단계의 화살표에는 ƒ 와 함수 이름, 범례가 보여야 한다', async ($, on) => {
  // Arrange
  setup(on)
  await $.session.start({ cwd: '/', surface: 'terminal', isInteractive: true })
  const stages = STAGES.map((s, i) => (i === 1 ? { ...s, io: { kind: 'call', head: 'saveLog(dto)' } } : s))

  // Act
  await $.tool.call({ tool: 'mcp__nyangmeong-tutor__tutor_chain', feature: '저장', boxes: BOXES, stages })
  const all = await texts($)

  // Assert
  expect(all.some(t => /ƒ saveLog\(dto\)/.test(t))).toBe(true)
  expect(all.some(t => /^ ƒ 함수 호출$/.test(t))).toBe(true)
})

test('왼쪽 레인으로 가는 단계는 왼쪽으로 꺾인 화살표로 이어져야 한다', async ($, on) => {
  // Arrange
  setup(on)
  await $.session.start({ cwd: '/', surface: 'terminal', isInteractive: true })
  const stages = [
    { name: '서버', lane: 'back', boxes: [0, 1] },
    { name: '화면', lane: 'front', boxes: [2, 3], io: { kind: 'http', head: 'GET /internal/ai/conversations' } },
    { name: '저장', lane: 'db', boxes: [4] },
  ]

  // Act
  await $.tool.call({ tool: 'mcp__nyangmeong-tutor__tutor_chain', feature: '역방향', boxes: BOXES, stages })
  const all = await texts($)

  // Assert
  expect(all.some(t => /╭─+╯/.test(t))).toBe(true)
  expect(all.some(t => /GET \/internal/.test(t))).toBe(true)
})

test('지금 단계 내용은 그 노드와 다음 화살표 사이에 설명·가운데 층·코드 순서로 펼쳐져야 한다', async ($, on) => {
  // Arrange
  setup(on)
  await $.session.start({ cwd: '/', surface: 'terminal', isInteractive: true })
  const stages = STAGES.map((s, i) => (i === 2 ? { ...s, desc: '값을 검사한다', branch: '400 칸별 오류' } : s))
  await $.tool.call({ tool: 'mcp__nyangmeong-tutor__tutor_chain', feature: '저장', boxes: BOXES, stages })

  // Act
  await $.tool.call({ tool: 'mcp__nyangmeong-tutor__tutor_focus', stage: 2 })
  const all = await texts($)

  // Assert
  const node = all.findIndex(t => /┃3\. 서버 검사/.test(t))
  const desc = all.findIndex(t => /^값을 검사한다$/.test(t))
  const branch = all.findIndex(t => /갈림길: 400 칸별 오류/.test(t))
  const io = all.findIndex(t => /^⇄ HTTP POST \/api\/logs$/.test(t))
  const code = all.findIndex(t => /content of (?:[A-Za-z]:)?[\\/]c\.java/.test(t))
  const code2 = all.findIndex(t => /content of (?:[A-Za-z]:)?[\\/]d\.java/.test(t))
  const nextNode = all.findIndex(t => /4\. DB 저장/.test(t))
  expect(node).toBeGreaterThanOrEqual(0)
  expect(desc).toBeGreaterThan(node)
  expect(branch).toBeGreaterThan(desc)
  expect(io).toBeGreaterThan(branch)
  expect(code).toBeGreaterThan(io)
  expect(code2).toBeGreaterThan(code)
  expect(nextNode).toBeGreaterThan(code2)
  expect(all.filter(t => /content of/.test(t)).length).toBe(2)
})

test('흐름도의 단계 노드를 누르면 그 단계로 넘어가야 한다', async ($, on) => {
  // Arrange
  setup(on)
  await $.session.start({ cwd: '/', surface: 'terminal', isInteractive: true })
  await $.tool.call({ tool: 'mcp__nyangmeong-tutor__tutor_chain', feature: '저장', boxes: BOXES, stages: STAGES })
  const ui = await $.ui.mount({ ...PANE, surface: 'terminal' })

  // Act
  await ui.press({ key: 'stage-2' } as any)
  await ui.unmount()

  // Assert
  const all = await texts($)
  expect(all.some(t => /단계 3\/4 · 3\. 서버 검사 \(③④\)/.test(t))).toBe(true)
  expect(all.some(t => /content of (?:[A-Za-z]:)?[\\/]c\.java/.test(t))).toBe(true)
  expect(all.some(t => /content of (?:[A-Za-z]:)?[\\/]a\.js/.test(t))).toBe(false)
})

test('노드를 빠르게 연달아 누르면 마지막으로 누른 단계가 남아야 한다', async ($, on) => {
  // Arrange
  setup(on)
  await $.session.start({ cwd: '/', surface: 'terminal', isInteractive: true })
  await $.tool.call({ tool: 'mcp__nyangmeong-tutor__tutor_chain', feature: '저장', boxes: BOXES, stages: STAGES })
  const ui = await $.ui.mount({ ...PANE, surface: 'terminal' })

  // Act
  await Promise.all([ui.press({ key: 'stage-1' } as any), ui.press({ key: 'stage-3' } as any), ui.press({ key: 'stage-2' } as any)])
  await ui.unmount()

  // Assert
  expect((await texts($)).some(t => /단계 3\/4/.test(t))).toBe(true)
})

test('다음 버튼을 연타하면 누른 횟수만큼 넘어가야 한다', async ($, on) => {
  // Arrange
  setup(on)
  await $.session.start({ cwd: '/', surface: 'terminal', isInteractive: true })
  await $.tool.call({ tool: 'mcp__nyangmeong-tutor__tutor_chain', feature: '저장', boxes: BOXES, stages: STAGES })
  const ui = await $.ui.mount({ ...PANE, surface: 'terminal' })

  // Act
  await Promise.all([1, 2, 3].map(() => ui.press({ key: 'tutor-next' } as any)))
  await ui.unmount()

  // Assert
  expect((await texts($)).some(t => /단계 4\/4/.test(t))).toBe(true)
})

test('소스를 연 채로 다음을 연타하면 소스가 강조된 박스의 파일이어야 한다', async ($, on) => {
  // Arrange: the second stage's file reads slowly
  const clock = mock.clock(on)
  const ctl = setup(on, '/b.js', clock)
  await $.session.start({ cwd: '/', surface: 'desktop', isInteractive: true })
  await $.tool.call({ tool: 'mcp__nyangmeong-tutor__tutor_chain', feature: '저장', boxes: BOXES, stages: STAGES })
  const ui = await $.ui.mount({ ...PANE, surface: 'desktop' })
  await ui.press({ key: 'open-0' } as any)
  await ui.unmount()
  const open = await $.ui.mount({ ...PANE, surface: 'desktop' })
  ctl.isSlow = true

  // Act
  const presses = [1, 2].map(() => open.press({ key: 'tutor-next' } as any))
  // Let both presses reach their file reads, then let the slow read finish last
  await clock.settle()
  await clock.advance(100)
  await Promise.all(presses)
  await open.unmount()

  // Assert
  const after = await $.ui.mount({ ...PANE, surface: 'desktop' })
  expect((await after.find({ type: 'Text', text: /단계 3\/4/ }))?.text).toBeTruthy()
  expect((await after.find({ type: 'Text', text: /📄 소스 · c\.java/ }))?.text).toBeTruthy()
  expect(await after.find({ type: 'Text', text: /📄 소스 · b\.js/ })).toBeFalsy()
  await after.unmount()
})

test('배치 버튼을 누르면 왼쪽 계단식 흐름도와 오른쪽 단계 내용으로 나뉘어야 한다', async ($, on) => {
  // Arrange
  setup(on)
  await $.session.start({ cwd: '/', surface: 'terminal', isInteractive: true })
  await $.tool.call({ tool: 'mcp__nyangmeong-tutor__tutor_chain', feature: '저장', boxes: BOXES, stages: STAGES })
  const wide = { ...PANE, props: { ...PANE.props, bodyColumns: 90 } }
  const ui = await $.ui.mount({ ...wide, surface: 'terminal' })

  // Act
  await ui.press({ key: 'tutor-layout' } as any)
  await ui.unmount()
  const side = await $.ui.mount({ ...wide, surface: 'terminal' })
  const all = (await side.findAll({ type: 'Text' })).map((t: any) => t.text ?? '')
  const layoutText = (await side.find({ type: 'Button', key: 'tutor-layout' } as any))?.text
  await side.press({ key: 'stage-2' } as any)
  await side.unmount()

  // Assert
  expect(layoutText).toContain('배치: 좌우')
  expect(all.some(t => /■프론트.*■백엔드.*■DB/.test(t))).toBe(true)
  expect(all.some(t => /POST \/api\/logs/.test(t))).toBe(true)
  expect(all.filter(t => /content of/.test(t)).length).toBe(1)
  const moved = await texts($, wide)
  expect(moved.some(t => /^⇄ HTTP POST \/api\/logs$/.test(t))).toBe(true)
  expect(moved.some(t => /content of (?:[A-Za-z]:)?[\\/]c\.java/.test(t))).toBe(true)
})

test('아코디언 배치는 레인을 열로 그려야 한다', async ($, on) => {
  // Arrange
  setup(on)
  await $.session.start({ cwd: '/', surface: 'terminal', isInteractive: true })

  // Act
  await $.tool.call({ tool: 'mcp__nyangmeong-tutor__tutor_chain', feature: '저장', boxes: BOXES, stages: STAGES })
  const all = await texts($)

  // Assert
  expect(all.some(t => /■/.test(t))).toBe(false)
  expect(all.some(t => /┄+ +┄+/.test(t))).toBe(true)
})
