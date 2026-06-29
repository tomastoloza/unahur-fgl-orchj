import { useState, useEffect, useRef } from 'react'
import Editor, { useMonaco } from '@monaco-editor/react'
import axios from 'axios'
import { Play, Terminal, CheckCircle2, XCircle, Code2, Bot } from 'lucide-react'
import { Button } from '@/components/ui/button'

function App() {
  const [code, setCode] = useState<string>('agente Programador {\n  rol: "Desarrollador Java Senior"\n}\n\ntarea EscribirCodigo {\n  responsable: Programador\n  prompt: "Escribe un "Hola Mundo" en Java"\n}\n\nflujo principal {\n  EscribirCodigo\n}')
  const [output, setOutput] = useState<{ type: 'success' | 'error' | 'idle', message: string, logs?: string[] }>({ type: 'idle', message: 'Ready to compile. Press Run or hit Cmd+Enter.' })
  const [isCompiling, setIsCompiling] = useState(false)
  const monaco = useMonaco()
  const editorRef = useRef<any>(null)

  const handleEditorMount = (editor: any) => {
    editorRef.current = editor
  }

  const compileCode = async (currentCode: string = code, isAuto: boolean = false) => {
    if (!isAuto) setIsCompiling(true)
    if (!isAuto) setOutput({ type: 'idle', message: 'Running LLM Engine (This may take a while)...' })
    
    try {
      const response = await axios.post('http://localhost:8080/api/compile', { code: currentCode, isAuto })
      
      if (monaco && editorRef.current) {
        monaco.editor.setModelMarkers(editorRef.current.getModel(), 'orchj', [])
      }

      if (response.data.success) {
        if (!isAuto) {
          setOutput({ type: 'success', message: response.data.message, logs: response.data.logs })
        }
      } else {
        const errorMsg = response.data.error
        if (!isAuto) setOutput({ type: 'error', message: errorMsg })
        
        // Parse error coordinates (e.g. "Syntax error at line 5 column 10")
        if (monaco && editorRef.current) {
          const match = errorMsg.match(/line (\d+) column (\d+)/i)
          if (match) {
            const line = parseInt(match[1], 10)
            const col = parseInt(match[2], 10)
            
            monaco.editor.setModelMarkers(editorRef.current.getModel(), 'orchj', [
              {
                startLineNumber: line,
                startColumn: col,
                endLineNumber: line,
                endColumn: col + 1, // Highlight the character
                message: errorMsg,
                severity: monaco.MarkerSeverity.Error
              }
            ])
          }
        }
      }
    } catch (error: any) {
      if (!isAuto) setOutput({ type: 'error', message: 'Network error: Make sure the Java backend is running on port 8080 and Docker Ollama is up.' })
    } finally {
      if (!isAuto) setIsCompiling(false)
    }
  }

  // Debounced auto-compile (only for syntax checking)
  useEffect(() => {
    const timeoutId = setTimeout(() => {
      compileCode(code, true)
    }, 600)
    return () => clearTimeout(timeoutId)
  }, [code])

  // Handle Cmd+Enter
  useEffect(() => {
    const handleKeyDown = (e: KeyboardEvent) => {
      if ((e.metaKey || e.ctrlKey) && e.key === 'Enter') {
        compileCode(code, false)
      }
    }
    window.addEventListener('keydown', handleKeyDown)
    return () => window.removeEventListener('keydown', handleKeyDown)
  }, [code])

  return (
    <div className="flex flex-col h-screen bg-slate-950 text-slate-50 font-sans selection:bg-indigo-500/30 overflow-hidden">
      {/* Header */}
      <header className="flex items-center justify-between px-6 py-3 border-b border-slate-800 bg-slate-900/50 backdrop-blur-md">
        <div className="flex items-center gap-3">
          <div className="p-2 bg-indigo-500/10 rounded-lg">
            <Code2 className="w-5 h-5 text-indigo-400" />
          </div>
          <div>
            <h1 className="text-sm font-semibold tracking-wide text-slate-200">OrchJ Studio</h1>
            <p className="text-xs text-slate-500">Advanced Agentic Orchestration Language</p>
          </div>
        </div>
        <Button 
          onClick={() => compileCode(code, false)} 
          disabled={isCompiling}
          className="bg-indigo-600 hover:bg-indigo-500 text-white shadow-lg shadow-indigo-500/20 transition-all"
        >
          {isCompiling ? <Bot className="w-4 h-4 mr-2 animate-bounce" /> : <Play className="w-4 h-4 mr-2" />}
          {isCompiling ? 'Running Agents...' : 'Run'}
        </Button>
      </header>

      {/* Main Editor Area */}
      <main className="flex-1 relative flex flex-col">
        <div className="flex-1 relative">
          <Editor
            height="100%"
            defaultLanguage="java"
            theme="vs-dark"
            value={code}
            onChange={(value) => setCode(value || '')}
            onMount={handleEditorMount}
            options={{
              minimap: { enabled: false },
              fontSize: 15,
              fontFamily: "'JetBrains Mono', 'Fira Code', monospace",
              padding: { top: 24, bottom: 24 },
              scrollBeyondLastLine: false,
              smoothScrolling: true,
              cursorBlinking: "smooth",
              cursorSmoothCaretAnimation: "on",
              formatOnPaste: true,
            }}
          />
        </div>

        {/* Console / Terminal Panel */}
        <div className="h-80 border-t border-slate-800 bg-[#0d1117] flex flex-col shadow-[0_-10px_40px_rgba(0,0,0,0.3)] z-10">
          <div className="flex items-center justify-between px-4 py-2 border-b border-slate-800/50 bg-[#161b22]">
            <div className="flex items-center gap-2">
              <Terminal className="w-4 h-4 text-slate-400" />
              <span className="text-xs font-medium text-slate-400 uppercase tracking-wider">Execution Output</span>
            </div>
            {isCompiling && (
               <span className="text-xs text-indigo-400 animate-pulse">Consultando LLM Local...</span>
            )}
          </div>
          <div className="flex-1 p-4 overflow-y-auto font-mono text-sm">
            {output.type === 'idle' && (
              <p className="text-slate-500 flex items-center gap-2">
                <span className="w-2 h-2 rounded-full bg-slate-600 animate-pulse" />
                {output.message}
              </p>
            )}
            {output.type === 'success' && (
              <div className="flex flex-col gap-3">
                <div className="flex items-start gap-3 text-emerald-400 bg-emerald-500/10 p-3 rounded-md border border-emerald-500/20">
                  <CheckCircle2 className="w-5 h-5 shrink-0 mt-0.5" />
                  <div>
                    <p className="font-medium">BUILD SUCCESS</p>
                    <p className="opacity-80 mt-1">{output.message}</p>
                  </div>
                </div>
                {/* Agent Logs */}
                {output.logs && output.logs.length > 0 && (
                  <div className="mt-2 bg-[#090c10] border border-slate-800 rounded-md p-4 space-y-3">
                    {output.logs.map((log, idx) => (
                       <div key={idx} className={`whitespace-pre-wrap ${log.startsWith('[AGENTE') ? 'text-indigo-300 font-semibold' : log.startsWith('<') ? 'text-slate-300 pl-4 border-l-2 border-slate-700' : 'text-slate-500'}`}>
                         {log}
                       </div>
                    ))}
                  </div>
                )}
              </div>
            )}
            {output.type === 'error' && (
              <div className="flex items-start gap-3 text-rose-400 bg-rose-500/10 p-3 rounded-md border border-rose-500/20">
                <XCircle className="w-5 h-5 shrink-0 mt-0.5" />
                <div>
                  <p className="font-medium">BUILD FAILED</p>
                  <pre className="opacity-80 mt-1 whitespace-pre-wrap font-sans text-[13px]">{output.message}</pre>
                </div>
              </div>
            )}
          </div>
        </div>
      </main>
    </div>
  )
}

export default App
