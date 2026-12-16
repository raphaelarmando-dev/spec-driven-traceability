import { describe, expect, it } from 'vitest'
import { editorLink } from './editor.ts'

describe('editorLink', () => {
  it('[REQ-008/AC-1] builds the absolute path for each editor', () => {
    expect(editorLink('vscode', 'D:/My Projects/repo', 'src/A.java')).toBe(
      'vscode://file/D:/My%20Projects/repo/src/A.java',
    )
    expect(editorLink('idea', '/home/dev/repo', 'src/A.java')).toBe('idea://open?file=/home/dev/repo/src/A.java')
  })

  it('[REQ-008/AC-2] goes to the line of the marker', () => {
    expect(editorLink('vscode', '/repo', 'src/ATest.java', 12)).toBe('vscode://file/repo/src/ATest.java:12')
    expect(editorLink('idea', '/repo', 'src/ATest.java', 12)).toBe('idea://open?file=/repo/src/ATest.java&line=12')
  })

  it('[REQ-008/AC-1] never opens a file outside the repository', () => {
    expect(editorLink('vscode', '/repo', '../secret.txt')).toBeNull()
    expect(editorLink('vscode', '/repo', '/etc/passwd')).toBeNull()
    expect(editorLink('vscode', undefined, 'src/A.java')).toBeNull()
  })
})
