import React, { useEffect, useMemo, useState } from 'react';
import { createRoot } from 'react-dom/client';
import './styles.css';

const API_BASE = 'http://localhost:8080';

function formatDate(value) {
  if (!value) return '-';
  return new Intl.DateTimeFormat('en-ID', {
    dateStyle: 'medium',
    timeStyle: 'short',
  }).format(new Date(value));
}

function statusClass(status) {
  return `status status-${status.toLowerCase().replace('_', '-')}`;
}

function App() {
  const [appeals, setAppeals] = useState([]);
  const [selectedId, setSelectedId] = useState(null);
  const [response, setResponse] = useState('');
  const [loading, setLoading] = useState(false);
  const [message, setMessage] = useState('');

  const selectedAppeal = useMemo(
    () => appeals.find((appeal) => appeal.id === selectedId) ?? appeals[0],
    [appeals, selectedId]
  );

  async function loadAppeals() {
    setLoading(true);
    setMessage('');
    try {
      const result = await fetch(`${API_BASE}/staff/appeals`);
      if (!result.ok) throw new Error('Could not load appeals');
      const data = await result.json();
      setAppeals(data);
      if (data.length > 0 && !data.some((appeal) => appeal.id === selectedId)) {
        setSelectedId(data[0].id);
      }
    } catch (error) {
      setMessage(error.message);
    } finally {
      setLoading(false);
    }
  }

  async function postResponse(event) {
    event.preventDefault();
    if (!selectedAppeal || !response.trim()) return;

    setLoading(true);
    setMessage('');
    try {
      const result = await fetch(`${API_BASE}/staff/appeals/${selectedAppeal.id}/response`, {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify({ response }),
      });
      if (!result.ok) throw new Error('Could not save response');
      setResponse('');
      setMessage('Officer response saved.');
      await loadAppeals();
    } catch (error) {
      setMessage(error.message);
    } finally {
      setLoading(false);
    }
  }

  async function runAdminAction(path, label) {
    setLoading(true);
    setMessage('');
    try {
      const result = await fetch(`${API_BASE}${path}`, { method: 'POST' });
      if (!result.ok) throw new Error(`${label} failed`);
      const data = await result.json();
      const [key, count] = Object.entries(data)[0];
      setMessage(`${label}: ${key} ${count}`);
      await loadAppeals();
    } catch (error) {
      setMessage(error.message);
    } finally {
      setLoading(false);
    }
  }

  useEffect(() => {
    loadAppeals();
  }, []);

  return (
    <main className="app-shell">
      <header className="topbar">
        <div>
          <h1>Customer Appeals</h1>
          <p>Staff intranet workflow</p>
        </div>
        <div className="actions">
          <button type="button" onClick={loadAppeals} disabled={loading}>
            Refresh
          </button>
          <button type="button" onClick={() => runAdminAction('/admin/sync', 'Sync now')} disabled={loading}>
            Sync now
          </button>
          <button type="button" onClick={() => runAdminAction('/admin/auto-close', 'Auto-close now')} disabled={loading}>
            Auto-close now
          </button>
        </div>
      </header>

      {message && <div className="notice">{message}</div>}

      <section className="workspace">
        <aside className="appeal-list">
          <div className="list-heading">
            <span>ID</span>
            <span>Customer</span>
            <span>Status</span>
          </div>
          {appeals.map((appeal) => (
            <button
              className={appeal.id === selectedAppeal?.id ? 'appeal-row selected' : 'appeal-row'}
              key={appeal.id}
              type="button"
              onClick={() => setSelectedId(appeal.id)}
            >
              <span>#{appeal.id}</span>
              <span>
                <strong>{appeal.customerName}</strong>
                <small>{appeal.subject}</small>
              </span>
              <span className={statusClass(appeal.status)}>{appeal.status.replace('_', ' ')}</span>
            </button>
          ))}
        </aside>

        <section className="detail">
          {selectedAppeal ? (
            <>
              <div className="detail-header">
                <div>
                  <h2>{selectedAppeal.subject}</h2>
                  <p>
                    #{selectedAppeal.id} from {selectedAppeal.customerName}
                  </p>
                </div>
                <span className={statusClass(selectedAppeal.status)}>{selectedAppeal.status.replace('_', ' ')}</span>
              </div>

              <dl className="metadata">
                <div>
                  <dt>Submitted</dt>
                  <dd>{formatDate(selectedAppeal.submittedAt)}</dd>
                </div>
                <div>
                  <dt>Last updated</dt>
                  <dd>{formatDate(selectedAppeal.lastUpdatedAt)}</dd>
                </div>
                <div>
                  <dt>Responded</dt>
                  <dd>{formatDate(selectedAppeal.respondedAt)}</dd>
                </div>
                <div>
                  <dt>Closed</dt>
                  <dd>{formatDate(selectedAppeal.closedAt)}</dd>
                </div>
              </dl>

              <article className="message-block">
                <h3>Customer message</h3>
                <p>{selectedAppeal.message}</p>
              </article>

              {selectedAppeal.officerResponse && (
                <article className="message-block response-block">
                  <h3>Officer response</h3>
                  <p>{selectedAppeal.officerResponse}</p>
                  {selectedAppeal.closeReason && <small>{selectedAppeal.closeReason}</small>}
                </article>
              )}

              <form className="response-form" onSubmit={postResponse}>
                <label htmlFor="response">Post officer response</label>
                <textarea
                  id="response"
                  value={response}
                  onChange={(event) => setResponse(event.target.value)}
                  rows="5"
                  placeholder="Write the response to the customer..."
                  disabled={selectedAppeal.status === 'CLOSED'}
                />
                <button type="submit" disabled={loading || selectedAppeal.status === 'CLOSED' || !response.trim()}>
                  Send response
                </button>
              </form>
            </>
          ) : (
            <div className="empty-state">No staff appeals yet. Run sync after submitting a public appeal.</div>
          )}
        </section>
      </section>
    </main>
  );
}

createRoot(document.getElementById('root')).render(<App />);
