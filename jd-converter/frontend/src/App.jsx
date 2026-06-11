import { useState, useRef, useCallback } from 'react'
import './App.css'

const STEPS = ['upload', 'processing', 'preview', 'done']

export default function App() {
  const [step, setStep] = useState('upload')
  const [file, setFile] = useState(null)
  const [preview, setPreview] = useState(null)
  const [error, setError] = useState(null)
  const [isDragging, setIsDragging] = useState(false)
  const [processingMsg, setProcessingMsg] = useState('')
  const fileInputRef = useRef(null)

  const MESSAGES = [
    'Extracting text from your document...',
    'Sending to Groq AI for analysis...',
    'Structuring into Deloitte JD format...',
    'Almost done...'
  ]

  const handleFile = (f) => {
    if (!f) return
    const allowed = ['application/pdf',
      'application/vnd.openxmlformats-officedocument.wordprocessingml.document']
    if (!allowed.includes(f.type) && !f.name.match(/\.(pdf|docx)$/i)) {
      setError('Only PDF and DOCX files are supported.')
      return
    }
    setFile(f)
    setError(null)
  }

  const handleDrop = useCallback((e) => {
    e.preventDefault()
    setIsDragging(false)
    const dropped = e.dataTransfer.files[0]
    handleFile(dropped)
  }, [])

  const handlePreview = async () => {
    if (!file) return
    setStep('processing')
    setError(null)

    let msgIdx = 0
    setProcessingMsg(MESSAGES[0])
    const interval = setInterval(() => {
      msgIdx = (msgIdx + 1) % MESSAGES.length
      setProcessingMsg(MESSAGES[msgIdx])
    }, 2000)

    try {
      const formData = new FormData()
      formData.append('file', file)

      const res = await fetch('/api/jd/preview', { method: 'POST', body: formData })
      clearInterval(interval)

      if (!res.ok) {
        const err = await res.json()
        throw new Error(err.error || 'Preview failed')
      }

      const data = await res.json()
      setPreview(data)
      setStep('preview')
    } catch (err) {
      clearInterval(interval)
      setError(err.message)
      setStep('upload')
    }
  }

  const handleDownload = async () => {
    if (!file) return
    setStep('processing')
    setProcessingMsg('Generating your Deloitte-formatted DOCX...')
    setError(null)

    try {
      const formData = new FormData()
      formData.append('file', file)

      const res = await fetch('/api/jd/convert', { method: 'POST', body: formData })

      if (!res.ok) {
        const err = await res.json()
        throw new Error(err.error || 'Conversion failed')
      }

      const blob = await res.blob()
      const url = URL.createObjectURL(blob)
      const a = document.createElement('a')
      const disposition = res.headers.get('content-disposition') || ''
      const match = disposition.match(/filename="?([^"]+)"?/)
      a.download = match ? match[1] : 'Deloitte_JD.docx'
      a.href = url
      document.body.appendChild(a)
      a.click()
      document.body.removeChild(a)
      URL.revokeObjectURL(url)
      setStep('done')
    } catch (err) {
      setError(err.message)
      setStep('preview')
    }
  }

  const reset = () => {
    setStep('upload'); setFile(null); setPreview(null); setError(null)
  }

  return (
    <div className="app">
      {/* ── NAV ── */}
      <nav className="nav">
        <div className="nav-inner">
          <div className="nav-logo">
            <span className="logo-text">Deloitte.</span>
            <div className="logo-dot" />
          </div>
          <span className="nav-title">JD Format Converter</span>
        </div>
      </nav>

      {/* ── HERO ── */}
      <section className="hero">
        <div className="hero-inner">
          <h1>Transform Any JD Into<br />Deloitte Format</h1>
          <p>Upload a PDF or DOCX job description — our AI instantly restructures it into Deloitte's branded format, ready for distribution.</p>
        </div>
      </section>

      {/* ── MAIN CONTENT ── */}
      <main className="main">
        {error && (
          <div className="alert alert-error">
            <span>⚠</span> {error}
          </div>
        )}

        {step === 'upload' && (
          <div className="card">
            <div
              className={`dropzone ${isDragging ? 'dragging' : ''} ${file ? 'has-file' : ''}`}
              onDragOver={(e) => { e.preventDefault(); setIsDragging(true) }}
              onDragLeave={() => setIsDragging(false)}
              onDrop={handleDrop}
              onClick={() => fileInputRef.current?.click()}
            >
              <input
                ref={fileInputRef}
                type="file"
                accept=".pdf,.docx"
                style={{ display: 'none' }}
                onChange={(e) => handleFile(e.target.files[0])}
              />
              {file ? (
                <div className="file-selected">
                  <div className="file-icon">📄</div>
                  <div className="file-name">{file.name}</div>
                  <div className="file-size">{(file.size / 1024).toFixed(1)} KB</div>
                  <button className="btn-link" onClick={(e) => { e.stopPropagation(); setFile(null) }}>
                    Remove
                  </button>
                </div>
              ) : (
                <div className="dropzone-prompt">
                  <div className="upload-icon">⬆</div>
                  <p><strong>Drag & drop</strong> your JD file here</p>
                  <p className="upload-hint">or click to browse — PDF or DOCX</p>
                </div>
              )}
            </div>

            {file && (
              <button className="btn btn-primary" onClick={handlePreview}>
                Preview & Convert →
              </button>
            )}

            <div className="format-badges">
              <span className="badge">PDF</span>
              <span className="badge">DOCX</span>
              <span className="badge badge-ai">Groq AI Powered</span>
            </div>
          </div>
        )}

        {step === 'processing' && (
          <div className="card card-center">
            <div className="spinner" />
            <p className="processing-msg">{processingMsg}</p>
            <div className="processing-steps">
              <Step label="Extract text" done />
              <Step label="AI parsing (Groq)" active />
              <Step label="Format to Deloitte" />
              <Step label="Generate DOCX" />
            </div>
          </div>
        )}

        {step === 'preview' && preview && (
          <div className="preview-layout">
            <div className="preview-doc">
              <DeloitteDocPreview data={preview} />
            </div>
            <div className="preview-sidebar">
              <div className="card sidebar-card">
                <h3>Parsed JD Data</h3>
                <Field label="Role Title" value={preview.roleTitle} />
                <Field label="Job Level" value={preview.jobLevel} />
                <Field label="Function" value={preview.function} />
                <Field label="Service Area" value={preview.serviceArea} />
                <Field label="Sub-Service Area" value={preview.subServiceArea} />
                <Field label="Location" value={preview.location} />
                <Field label="Experience" value={preview.experience} />
                <Field label="Education" value={preview.education} />
                <div className="sidebar-actions">
                  <button className="btn btn-primary" onClick={handleDownload}>
                    ⬇ Download DOCX
                  </button>
                  <button className="btn btn-outline" onClick={reset}>
                    ← New JD
                  </button>
                </div>
              </div>
            </div>
          </div>
        )}

        {step === 'done' && (
          <div className="card card-center">
            <div className="success-icon">✓</div>
            <h2>Download Complete!</h2>
            <p>Your Deloitte-formatted JD has been saved to your downloads folder.</p>
            <button className="btn btn-primary" onClick={reset}>Convert Another JD</button>
          </div>
        )}
      </main>

      {/* ── HOW IT WORKS ── */}
      {step === 'upload' && (
        <section className="how-it-works">
          <div className="main">
            <h2 className="section-title">How It Works</h2>
            <div className="steps-grid">
              <HowStep n="01" title="Upload" desc="Drop any PDF or DOCX job description." />
              <HowStep n="02" title="AI Parsing" desc="Groq LLM extracts role, responsibilities, skills and qualifications." />
              <HowStep n="03" title="Format" desc="Our engine maps content into Deloitte's official JD structure." />
              <HowStep n="04" title="Download" desc="Get a polished DOCX in Deloitte brand colours, ready to share." />
            </div>
          </div>
        </section>
      )}
    </div>
  )
}

function Step({ label, done, active }) {
  return (
    <div className={`step-item ${done ? 'done' : ''} ${active ? 'active' : ''}`}>
      <div className="step-dot" />
      <span>{label}</span>
    </div>
  )
}

function Field({ label, value }) {
  if (!value) return null
  return (
    <div className="field">
      <span className="field-label">{label}</span>
      <span className="field-value">{value}</span>
    </div>
  )
}

function HowStep({ n, title, desc }) {
  return (
    <div className="how-step">
      <div className="how-num">{n}</div>
      <h3>{title}</h3>
      <p>{desc}</p>
    </div>
  )
}

function DeloitteDocPreview({ data }) {
  return (
    <div className="doc-preview">
      {/* Header Band */}
      <div className="doc-header-band">
        <div className="doc-header-breadcrumb">
          {[data.function, data.serviceArea, data.subServiceArea, data.roleTitle, data.jobLevel]
            .filter(Boolean).join(' | ')}
        </div>
        <div className="doc-header-title">{data.roleTitle || 'Job Description'}</div>
        <div className="doc-header-sub">
          {[data.function, data.serviceArea].filter(Boolean).join(' ')}
          {data.subServiceArea ? ' – ' + data.subServiceArea : ''}
        </div>
      </div>

      <div className="doc-body">
        {/* Tagline */}
        <p className="doc-tagline">Your potential, unleashed.</p>
        <p className="doc-intro">
          India's impact on the global economy has increased at an exponential rate and Deloitte
          presents an opportunity to unleash and realize your potential amongst cutting edge leaders,
          and organizations shaping the future of the region, and indeed, the world beyond.
        </p>

        {/* The Team */}
        <DocSection title="The Team">
          <p>{data.teamDescription || 'Our team delivers innovative technology solutions that shape the future.'}</p>
        </DocSection>

        {/* Work Profile */}
        <DocSection title="Your work profile">
          <p>
            As a <strong>{data.roleTitle}</strong> in our{' '}
            <strong>{data.subServiceArea || data.serviceArea}</strong> you'll build and nurture
            positive working relationships with teams and clients with the intention to exceed client expectations.
          </p>
          <br />
          <p><strong>Role Description – </strong>{data.roleDescription}</p>
        </DocSection>

        {/* Responsibilities */}
        {data.responsibilities?.length > 0 && (
          <DocSection title="">
            <p><strong>Key Responsibilities:</strong></p>
            <ul className="doc-list">
              {data.responsibilities.map((r, i) => <li key={i}>{r}</li>)}
            </ul>
          </DocSection>
        )}

        {/* Qualifications */}
        {data.desiredQualifications?.length > 0 && (
          <DocSection title="">
            <p><strong>As a prospective candidate, you should possess:</strong></p>
            <ul className="doc-list">
              {data.desiredQualifications.map((q, i) => <li key={i}>{q}</li>)}
            </ul>
          </DocSection>
        )}

        {/* Desired Quals */}
        <DocSection title="">
          <p><strong>Desired qualifications</strong></p>
          <ul className="doc-list">
            {data.experience && <li>Total experience – {data.experience}</li>}
            {data.education && <li>{data.education}</li>}
            {data.certifications?.map((c, i) => <li key={i}>{c}</li>)}
          </ul>
        </DocSection>

        {/* Location */}
        <DocSection title="">
          <p><strong>Location and way of working.</strong></p>
          <ul className="doc-list">
            <li>Base location: {data.location || 'PAN India'}</li>
            <li>{data.wayOfWorking || 'Hybrid'} is our default way of working.</li>
          </ul>
        </DocSection>

        {/* Footer */}
        <div className="doc-footer">
          © Deloitte Touche Tohmatsu India LLP. All rights reserved.
        </div>
      </div>
    </div>
  )
}

function DocSection({ title, children }) {
  return (
    <div className="doc-section">
      {title && (
        <>
          <div className="doc-section-rule" />
          <h3 className="doc-section-title">{title}</h3>
        </>
      )}
      <div className="doc-section-body">{children}</div>
    </div>
  )
}
