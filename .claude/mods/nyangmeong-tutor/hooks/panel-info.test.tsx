import { expect, test } from 'claude-code/testing'

const PANE = {
  plugin: 'nyangmeong-tutor',
  component: 'Pane',
  requestId: 'nyangmeong-tutor',
  props: {
    title: '튜터 · 코드 체인',
    isFocused: false,
    bodyColumns: 60,
    placement: 'dock',
    scroll: { offset: 0, bodyRows: 40 },
    view: {},
  },
} as const

test('/tutor-panel 답에 패널이 마지막으로 그릴 때 받은 표면과 칸 수가 붙어야 한다', async ($, on) => {
  // Arrange
  on('command.register', () => ({ value: { command: 'tutor-panel' } }))
  on('tool.register', (_, e) => ({ value: { tool: 'mcp__nyangmeong-tutor__' + e.name } }))
  on('ui.open', () => ({ value: { isPlaced: true } }))
  on('session.start', (_, e) => ({ cwd: e.cwd }))
  await $.session.start({ cwd: '/', surface: 'terminal', isInteractive: true })

  for (const [surface, body] of [['terminal', 72], ['vscode', 48]] as const) {
    // Act
    const ui = await $.ui.mount({ ...PANE, surface, props: { ...PANE.props, bodyColumns: body } } as any)
    await ui.unmount()
    const res: any = await $.command.run({ command: 'tutor-panel' } as any)

    // Assert
    expect(String(res.text)).toContain('튜터 패널을 열었습니다.')
    expect(String(res.text)).toContain(`마지막 그림: ${surface} · 폭 ${body}칸`)
  }
})
