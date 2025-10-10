import React, { useMemo, useState } from 'react'
import './App.css'
import { API_CONFIG, getApiUrl } from './config'

function App() {
  const [activeSection, setActiveSection] = useState('Data Generation')
  const [prompt, setPrompt] = useState('')
  const [ddlFileName, setDdlFileName] = useState('')
  const [uploadStatus, setUploadStatus] = useState('')
  const [uploadError, setUploadError] = useState('')
  const [isUploading, setIsUploading] = useState(false)
  const [temperature, setTemperature] = useState(0.5)
  const [maxTokens, setMaxTokens] = useState(100)
  const [dataset, setDataset] = useState('users')
  const [quickEdit, setQuickEdit] = useState('')
  const [rows, setRows] = useState([
    { id: '001', name: 'Sample Data 1', category: 'Category A', value: 245.5 },
    { id: '002', name: 'Sample Data 2', category: 'Category B', value: 127.8 },
    { id: '003', name: 'Sample Data 3', category: 'Category A', value: 389.2 },
  ])

  const datasets = useMemo(() => ['users', 'orders', 'products'], [])

  async function handleUploadDdl(event) {
    const file = event.target.files?.[0]
    if (!file) return
    
    setDdlFileName(file.name)
    setIsUploading(true)
    setUploadStatus('')
    setUploadError('')
    
    const formData = new FormData()
    formData.append('file', file)
    
    try {
      const response = await fetch(getApiUrl(API_CONFIG.UPLOAD_ENDPOINT), {
        method: 'POST',
        body: formData
      })
      
      // Check if response is JSON
      const contentType = response.headers.get('content-type')
      if (!contentType || !contentType.includes('application/json')) {
        const text = await response.text()
        console.error('Non-JSON response:', text)
        if (response.status === 404) {
          setUploadError('Backend API not found. Is the backend server running on port 8080?')
        } else {
          setUploadError(`Server error (${response.status}): Expected JSON response but got ${contentType || 'unknown type'}`)
        }
        return
      }
      
      const data = await response.json()
      
      if (response.ok && data.success) {
        setUploadStatus(`File "${data.fileName}" uploaded successfully! (Size: ${data.fileSize} bytes)`)
        console.log('Upload response:', data)
      } else {
        setUploadError(data.error || 'Upload failed')
      }
    } catch (error) {
      console.error('Upload error:', error)
      if (error.name === 'TypeError' && error.message.includes('fetch')) {
        setUploadError('Cannot connect to backend. Please ensure the backend is running on port 8080.')
      } else {
        setUploadError(`Upload failed: ${error.message}`)
      }
    } finally {
      setIsUploading(false)
      // Clear file input so the same file can be re-uploaded
      event.target.value = ''
    }
  }

  function handleGenerate() {
    // Placeholder action: append a synthetic row
    const nextIndex = (rows.length + 1).toString().padStart(3, '0')
    const newRow = {
      id: nextIndex,
      name: `Sample Data ${rows.length + 1}`,
      category: Math.random() > 0.5 ? 'Category A' : 'Category B',
      value: Number((Math.random() * 400).toFixed(2)),
    }
    setRows(prev => [...prev, newRow])
  }

  function handleSubmitQuickEdit() {
    if (!quickEdit.trim()) return
    // For demo, prepend note to first row name
    setRows(prev => prev.map((r, i) => (i === 0 ? { ...r, name: `${r.name} (${quickEdit})` } : r)))
    setQuickEdit('')
  }

  return (
    <div className="app">
      <aside className="sidebar">
        <div className="sidebar-title">Data Assistant</div>
        <nav className="sidebar-nav">
          <button
            className={`sidebar-item ${activeSection === 'Data Generation' ? 'active' : ''}`}
            onClick={() => setActiveSection('Data Generation')}
          >
            <span className="sidebar-icon">🗂️</span>
            <span>Data Generation</span>
          </button>
          <button
            className={`sidebar-item ${activeSection === 'Talk to your data' ? 'active' : ''}`}
            onClick={() => setActiveSection('Talk to your data')}
          >
            <span className="sidebar-icon">💬</span>
            <span>Talk to your data</span>
          </button>
        </nav>
      </aside>

      <main className="main">
        <section className="panel">
          <div className="field">
            <label className="label">Prompt</label>
            <input
              className="input"
              type="text"
              placeholder="Enter your prompt here..."
              value={prompt}
              onChange={e => setPrompt(e.target.value)}
            />
          </div>

          <div className="row">
            <label htmlFor="ddl-upload" className={`button button-secondary ${isUploading ? 'disabled' : ''}`}>
              <span className="button-icon">{isUploading ? '⏳' : '⬆️'}</span>
              {isUploading ? 'Uploading...' : 'Upload DDL Schema'}
            </label>
            <input id="ddl-upload" type="file" accept=".sql,.json,.ddl" onChange={handleUploadDdl} hidden disabled={isUploading} />
            <div className="helper-text">
              Supported formats: SQL, JSON {ddlFileName && `— ${ddlFileName}`}
            </div>
          </div>
          
          {uploadStatus && (
            <div className="status-message success">
              ✅ {uploadStatus}
            </div>
          )}
          
          {uploadError && (
            <div className="status-message error">
              ❌ {uploadError}
            </div>
          )}

          <div className="section-title">Advanced Parameters</div>
          <div className="advanced-grid">
            <div className="field">
              <label className="label">Temperature</label>
              <input
                className="slider"
                type="range"
                min="0"
                max="1"
                step="0.01"
                value={temperature}
                onChange={e => setTemperature(Number(e.target.value))}
              />
            </div>
            <div className="field">
              <label className="label">Max Tokens</label>
              <input
                className="input"
                type="number"
                min="1"
                value={maxTokens}
                onChange={e => setMaxTokens(Number(e.target.value))}
              />
            </div>
          </div>

          <div className="actions">
            <button className="button" onClick={handleGenerate}>Generate</button>
          </div>
        </section>

        <section className="panel">
          <div className="panel-header">
            <div className="panel-title">Data Preview</div>
            <select className="select" value={dataset} onChange={e => setDataset(e.target.value)}>
              {datasets.map(d => (
                <option key={d} value={d}>{d}</option>
              ))}
            </select>
          </div>

          <div className="table-wrapper">
            <table className="table">
              <thead>
                <tr>
                  <th>ID</th>
                  <th>Name</th>
                  <th>Category</th>
                  <th>Value</th>
                </tr>
              </thead>
              <tbody>
                {rows.map(row => (
                  <tr key={row.id}>
                    <td>{row.id}</td>
                    <td>{row.name}</td>
                    <td>{row.category}</td>
                    <td>{row.value.toFixed(2)}</td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>

          <div className="quick-edit">
            <input
              className="input"
              type="text"
              placeholder="Enter quick edit instructions..."
              value={quickEdit}
              onChange={e => setQuickEdit(e.target.value)}
            />
            <button className="button" onClick={handleSubmitQuickEdit}>Submit</button>
          </div>
        </section>
      </main>
    </div>
  )
}

export default App