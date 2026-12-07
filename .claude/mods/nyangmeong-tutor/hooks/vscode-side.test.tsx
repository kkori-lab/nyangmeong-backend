import { expect, test } from 'claude-code/testing'

const PANE = {
  plugin: 'nyangmeong-tutor',
  component: 'Pane',
  requestId: 'nyangmeong-tutor',
  props: {
    title: '튜터 · 코드 체인',
    isFocused: false,
    bodyColumns: 64,
    placement: 'dock',
    scroll: { offset: 0, bodyRows: 40 },
    view: {},
  },
} as const

test('좌우 배치에서 VS Code는 좌우 칸 너비를 비율로, 터미널·데스크톱은 칸 수로 줘야 한다', async ($, on) => {
  // Arrange
  on('command.register', () => ({ value: { command: 'tutor-panel' } }))
  on('tool.register', (_, e) => ({ value: { tool: 'mcp__nyangmeong-tutor__' + e.name } }))
  on('ui.open', () => ({ value: { isPlaced: true } }))
  on('session.start', (_, e) => ({ cwd: e.cwd }))
  on('fs.read', () => ({ value: 'a\nb\nc' }))
  await $.session.start({ cwd: '/', surface: 'terminal', isInteractive: true })
  await $.tool.call({
    tool: 'mcp__nyangmeong-tutor__tutor_chain',
    feature: '화면 이동 안내',
    boxes: [
      { title: '입력', file: '/a.js', lane: 'front', ranges: [[1, 2]] },
      { title: '저장', file: '/b.java', lane: 'back', ranges: [[1, 3]] },
    ],
  })
  const first = await $.ui.mount({ ...PANE, surface: 'terminal' })
  await first.press({ key: 'tutor-layout' } as any)
  await first.unmount()

  // Act
  const widths: Record<string, unknown[]> = {}
  for (const surface of ['vscode', 'terminal', 'desktop'] as const) {
    const ui = await $.ui.mount({ ...PANE, surface })
    widths[surface] = [
      (await ui.find({ type: 'Box', key: 'tutor-side-left' }))?.props.width,
      (await ui.find({ type: 'Box', key: 'tutor-side-right' }))?.props.width,
    ]
    await ui.unmount()
  }

  // Assert
  expect(widths.vscode).toEqual(['45%', '54%'])
  expect(widths.terminal).toEqual([28, 35])
  expect(widths.desktop).toEqual([28, 35])
})
