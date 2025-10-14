import React, { useState, useEffect, useMemo } from 'react'
import './App.css'
import { API_CONFIG, getApiUrl } from './config'
import JSZip from 'jszip'

function App() {
  const [activeSection, setActiveSection] = useState('Data Generation')
  const [prompt, setPrompt] = useState('')
  const [ddlFileName, setDdlFileName] = useState('')
  const [uploadStatus, setUploadStatus] = useState('')
  const [uploadError, setUploadError] = useState('')
  const [isUploading, setIsUploading] = useState(false)
  const [temperature, setTemperature] = useState(0.5)
  const [maxTokens, setMaxTokens] = useState(100)
  const [searchableValue, setSearchableValue] = useState('')
  const [searchableOpen, setSearchableOpen] = useState(false)
  const [searchTerm, setSearchTerm] = useState('')
  const [ddlFiles, setDdlFiles] = useState([])
  const [isLoadingFiles, setIsLoadingFiles] = useState(false)
  const [isGenerating, setIsGenerating] = useState(false)
  const [generationResponse, setGenerationResponse] = useState('')
  const [generationError, setGenerationError] = useState('')
  const [parsedData, setParsedData] = useState(null)
  const [selectedTable, setSelectedTable] = useState('')
  const [isResponseExpanded, setIsResponseExpanded] = useState(false)

  // Fetch DDL files from API
  useEffect(() => {
    async function fetchDdlFiles() {
      setIsLoadingFiles(true)
      try {
        const response = await fetch('http://localhost:8080/api/v1/files', {
          method: 'GET',
          headers: {
            'Content-Type': 'application/json'
          }
        })
        
        if (response.ok) {
          const data = await response.json()
          // API returns { files: [...], count: N, success: true }
          if (data.success && data.files) {
            setDdlFiles(Array.isArray(data.files) ? data.files : [])
          } else {
            setDdlFiles([])
          }
        } else {
          console.error('Failed to fetch DDL files:', response.status)
          setDdlFiles([])
        }
      } catch (error) {
        console.error('Error fetching DDL files:', error)
        setDdlFiles([])
      } finally {
        setIsLoadingFiles(false)
      }
    }
    
    fetchDdlFiles()
  }, [])

  // Filter files based on search term
  const filteredFiles = useMemo(() => {
    if (!searchTerm) return ddlFiles
    return ddlFiles.filter(file => 
      file.toLowerCase().includes(searchTerm.toLowerCase())
    )
  }, [ddlFiles, searchTerm])

  // Function to refresh DDL files list
  async function refreshDdlFiles() {
    try {
      const response = await fetch('http://localhost:8080/api/v1/files', {
        method: 'GET',
        headers: {
          'Content-Type': 'application/json'
        }
      })
      
      if (response.ok) {
        const data = await response.json()
        // API returns { files: [...], count: N, success: true }
        if (data.success && data.files) {
          setDdlFiles(Array.isArray(data.files) ? data.files : [])
        }
      }
    } catch (error) {
      console.error('Error refreshing DDL files:', error)
    }
  }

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
        // Refresh the files list after successful upload
        refreshDdlFiles()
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

  // Helper function to format column names
  function formatColumnName(columnName) {
    return columnName
      .split('_')
      .map(word => word.charAt(0).toUpperCase() + word.slice(1))
      .join(' ')
  }

  // Function to convert table data to CSV format
  function convertToCSV(tableName, tableData) {
    if (!tableData || tableData.length === 0) {
      return ''
    }

    // Get column headers from the first row
    const headers = Object.keys(tableData[0])
    
    // Create CSV header row
    const csvHeader = headers.join(',')
    
    // Create CSV data rows
    const csvRows = tableData.map(row => {
      return headers.map(header => {
        const value = row[header]
        // Handle null/undefined values
        if (value === null || value === undefined) {
          return ''
        }
        // Escape quotes and wrap in quotes if contains comma, quote, or newline
        const stringValue = String(value)
        if (stringValue.includes(',') || stringValue.includes('"') || stringValue.includes('\n')) {
          return `"${stringValue.replace(/"/g, '""')}"`
        }
        return stringValue
      }).join(',')
    })
    
    return [csvHeader, ...csvRows].join('\n')
  }

  // Function to download all tables as CSV files in a ZIP archive
  async function handleDownloadAll() {
    if (!parsedData || Object.keys(parsedData).length === 0) {
      alert('No data available to download')
      return
    }

    try {
      const zip = new JSZip()
      
      // Convert each table to CSV and add to zip
      Object.keys(parsedData).forEach(tableName => {
        const csvContent = convertToCSV(tableName, parsedData[tableName])
        if (csvContent) {
          zip.file(`${tableName}.csv`, csvContent)
        }
      })
      
      // Generate the zip file
      const zipBlob = await zip.generateAsync({ type: 'blob' })
      
      // Create download link
      const url = URL.createObjectURL(zipBlob)
      const link = document.createElement('a')
      link.href = url
      link.download = 'data_export.zip'
      document.body.appendChild(link)
      link.click()
      document.body.removeChild(link)
      
      // Clean up the URL object
      URL.revokeObjectURL(url)
    } catch (error) {
      console.error('Error creating zip file:', error)
      alert('Failed to create download file. Please try again.')
    }
  }

  async function handleGenerate() {
    // Validate inputs
    if (!prompt.trim()) {
      setGenerationError('Please enter a prompt')
      return
    }
    
    if (!searchableValue) {
      setGenerationError('Please select a DDL file from the dropdown')
      return
    }
    
    setIsGenerating(true)
    setGenerationResponse('')
    setGenerationError('')
    setIsResponseExpanded(false)
    // Clear previous data preview
    setParsedData(null)
    setSelectedTable('')
    
    try {
      const response = await fetch(getApiUrl(API_CONFIG.MESSAGE_ENDPOINT), {
        method: 'POST',
        headers: {
          'Content-Type': 'application/json'
        },
        body: JSON.stringify({
          prompt: prompt,
          context: searchableValue  // Send the selected DDL file name as context
        })
      })
      
      // Check if response is JSON
      const contentType = response.headers.get('content-type')
      if (!contentType || !contentType.includes('application/json')) {
        const text = await response.text()
        console.error('Non-JSON response:', text)
        if (response.status === 404) {
          setGenerationError('Backend API not found. Is the backend server running on port 8080?')
        } else {
          setGenerationError(`Server error (${response.status}): Expected JSON response but got ${contentType || 'unknown type'}`)
        }
        return
      }
      
      const data = await response.json()
      
      if (response.ok && data.success) {
        setGenerationResponse(data.response)
        console.log('Generation response:', data)
        
        // Try to parse the response as JSON
        try {
          // Clean up the response - remove markdown code blocks if present
          let cleanedResponse = data.response.trim()
          
          // Remove markdown code blocks (```json ... ``` or ``` ... ```)
          if (cleanedResponse.startsWith('```')) {
            const firstNewline = cleanedResponse.indexOf('\n')
            const lastBackticks = cleanedResponse.lastIndexOf('```')
            
            if (firstNewline !== -1 && lastBackticks !== -1) {
              cleanedResponse = cleanedResponse.substring(firstNewline + 1, lastBackticks).trim()
            }
          }
          
          const parsed = JSON.parse(cleanedResponse)
          setParsedData(parsed)
          // Set the first table as selected by default
          const tableNames = Object.keys(parsed)
          if (tableNames.length > 0) {
            setSelectedTable(tableNames[0])
          }
        } catch (parseError) {
          console.log('Response is not JSON, displaying as text:', parseError)
          setParsedData(null)
          setSelectedTable('')
        }
      } else {
        setGenerationError(data.error || 'Generation failed')
      }
    } catch (error) {
      console.error('Generation error:', error)
      if (error.name === 'TypeError' && error.message.includes('fetch')) {
        setGenerationError('Cannot connect to backend. Please ensure the backend is running on port 8080.')
      } else {
        setGenerationError(`Generation failed: ${error.message}`)
      }
    } finally {
      setIsGenerating(false)
    }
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
          <div className="row">
            <label htmlFor="ddl-upload" className={`button button-secondary ${isUploading ? 'disabled' : ''}`}>
              <span className="button-icon">{isUploading ? '⏳' : '⬆️'}</span>
              {isUploading ? 'Uploading...' : 'Upload DDL Schema'}
            </label>
            <input id="ddl-upload" type="file" accept=".sql,.json,.ddl" onChange={handleUploadDdl} hidden disabled={isUploading} />
            <div className="helper-text">
              Supported formats: SQL, JSON {ddlFileName && `— ${ddlFileName}`}
            </div>
            <div className="searchable-dropdown-container" style={{ position: 'relative', marginLeft: 'auto' }}>
              <label className="label">Choose existing DDL file</label>
              <input
                className="input"
                type="text"
                placeholder={isLoadingFiles ? 'Loading files...' : 'Search...'}
                value={searchTerm}
                onChange={e => setSearchTerm(e.target.value)}
                onFocus={() => setSearchableOpen(true)}
                onBlur={() => setTimeout(() => setSearchableOpen(false), 200)}
                style={{ width: '200px', padding: '8px' }}
                disabled={isLoadingFiles}
              />
              {searchableOpen && (
                <div className="searchable-dropdown-list" style={{
                  position: 'absolute',
                  top: '100%',
                  left: 0,
                  right: 0,
                  backgroundColor: 'white',
                  border: '1px solid #ccc',
                  borderRadius: '4px',
                  marginTop: '4px',
                  maxHeight: '200px',
                  overflowY: 'auto',
                  boxShadow: '0 2px 8px rgba(0,0,0,0.15)',
                  zIndex: 1000
                }}>
                  {isLoadingFiles ? (
                    <div style={{ padding: '8px', color: '#999', textAlign: 'center' }}>
                      Loading...
                    </div>
                  ) : filteredFiles.length > 0 ? (
                    filteredFiles.map((file, index) => (
                      <div
                        key={index}
                        style={{
                          padding: '8px 12px',
                          cursor: 'pointer',
                          borderBottom: index < filteredFiles.length - 1 ? '1px solid #f0f0f0' : 'none',
                          transition: 'background-color 0.2s'
                        }}
                        onMouseDown={() => {
                          setSearchableValue(file)
                          setSearchTerm(file)
                          setSearchableOpen(false)
                        }}
                        onMouseEnter={(e) => e.currentTarget.style.backgroundColor = '#f5f5f5'}
                        onMouseLeave={(e) => e.currentTarget.style.backgroundColor = 'white'}
                      >
                        {file}
                      </div>
                    ))
                  ) : (
                    <div style={{ padding: '8px', color: '#999', textAlign: 'center' }}>
                      {ddlFiles.length === 0 ? 'No files available' : 'No matching files'}
                    </div>
                  )}
                </div>
              )}
            </div>
          </div>

          <div className="field">
            <label className="label">Prompt</label>
            <input
              className="input"
              type="text"
              placeholder="Enter your prompt here..."
              value={prompt}
              onChange={e => setPrompt(e.target.value)}
              onKeyDown={e => {
                if (e.key === 'Enter' && !isGenerating) {
                  handleGenerate()
                }
              }}
            />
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
          
          {generationResponse && (
            <div 
              className={`status-message success collapsible ${isResponseExpanded ? 'expanded' : 'collapsed'}`}
              onClick={() => setIsResponseExpanded(!isResponseExpanded)}
              title="Click to expand/collapse"
            >
              <div className="status-message-header">
                <span>✅ Response:</span>
                <span className="expand-icon">{isResponseExpanded ? '▼' : '▶'}</span>
              </div>
              <div className="status-message-content">
                {isResponseExpanded 
                  ? generationResponse 
                  : generationResponse.split('\n')[0] + (generationResponse.includes('\n') ? '...' : '')
                }
              </div>
            </div>
          )}
          
          {generationError && (
            <div className="status-message error">
              ❌ {generationError}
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
            <button 
              className={`button ${isGenerating ? 'disabled' : ''}`} 
              onClick={handleGenerate}
              disabled={isGenerating}
            >
              {isGenerating ? '⏳ Generating...' : 'Generate'}
            </button>
          </div>
        </section>

        <section className="panel">
          <div className="panel-header">
            <div className="panel-title">Data Preview</div>
          </div>

          {parsedData ? (
            <>
              {/* Table Tabs */}
              <div className="table-tabs">
                {Object.keys(parsedData).map(tableName => (
                  <button
                    key={tableName}
                    className={`table-tab ${selectedTable === tableName ? 'active' : ''}`}
                    onClick={() => setSelectedTable(tableName)}
                  >
                    {tableName} ({parsedData[tableName].length})
                  </button>
                ))}
              </div>

              {/* Dynamic Table */}
              {selectedTable && parsedData[selectedTable] && parsedData[selectedTable].length > 0 ? (
                <>
                  <div className="table-info">
                    Showing {parsedData[selectedTable].length} row{parsedData[selectedTable].length !== 1 ? 's' : ''}
                  </div>
                  <div className="table-wrapper">
                    <table className="table">
                      <thead>
                        <tr>
                          {Object.keys(parsedData[selectedTable][0]).map(column => (
                            <th key={column} title={column}>{formatColumnName(column)}</th>
                          ))}
                          <th style={{ width: '100px', textAlign: 'center' }}>
                            <button 
                              className="download-all-button"
                              onClick={handleDownloadAll}
                              title="Download all tables as CSV files in ZIP archive"
                            >
                              <span style={{ marginRight: '5px' }}>⬇️</span>
                              All
                            </button>
                          </th>
                        </tr>
                      </thead>
                      <tbody>
                        {parsedData[selectedTable].map((row, rowIndex) => (
                          <tr key={rowIndex}>
                            {Object.keys(parsedData[selectedTable][0]).map(column => (
                              <td key={column} title={row[column]}>
                                {row[column] !== null && row[column] !== undefined 
                                  ? String(row[column]) 
                                  : '—'}
                              </td>
                            ))}
                            <td></td>
                          </tr>
                        ))}
                      </tbody>
                    </table>
                  </div>
                </>
              ) : (
                <div className="empty-state">
                  <p>No data available for {selectedTable}</p>
                </div>
              )}
            </>
          ) : (
            <div className="empty-state">
              <p>📊 No data to preview yet. Click "Generate" to load data.</p>
            </div>
          )}
        </section>
      </main>
    </div>
  )
}

export default App