import { useMemo, useState } from 'react';

const defaultRequest = {
  description: 'Request to update timeout configuration for partner testing',
  serviceName: 'payment-service',
  ticketType: 'RITM',
  environment: 'uat'
};

function pretty(value) {
  return JSON.stringify(value, null, 2);
}

export default function App() {
  const [request, setRequest] = useState(defaultRequest);
  const [response, setResponse] = useState(null);
  const [error, setError] = useState('');
  const [loading, setLoading] = useState(false);

  const requestJson = useMemo(() => pretty(request), [request]);
  const responseJson = useMemo(() => (response ? pretty(response) : ''), [response]);

  function updateField(field, value) {
    setRequest((current) => ({ ...current, [field]: value }));
  }

  async function submit(event) {
    event.preventDefault();
    setLoading(true);
    setError('');

    try {
      const res = await fetch('/api/predictions', {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify(request)
      });

      const data = await res.json();

      if (!res.ok) {
        throw new Error(data?.message || 'Request failed');
      }

      setResponse(data);
    } catch (err) {
      setError(err.message || 'Something went wrong');
      setResponse(null);
    } finally {
      setLoading(false);
    }
  }

  return (
    <main className="shell">
      <header className="hero">
        <div>
          <p className="eyebrow">MVP request / response viewer</p>
          <h1>Ticket Resolution AI</h1>
          <p className="subtitle">
            Type an INC or RITM request, send it to the backend, and inspect the raw JSON that comes back.
          </p>
        </div>
        <div className="status-chip">{loading ? 'Processing...' : 'Ready'}</div>
      </header>

      <section className="layout">
        <form className="panel" onSubmit={submit}>
          <div className="panel-head">
            <h2>Request</h2>
            <button type="submit" className="primary-btn" disabled={loading}>
              {loading ? 'Sending' : 'Send Request'}
            </button>
          </div>

          <label>
            Description
            <textarea
              rows="5"
              value={request.description}
              onChange={(e) => updateField('description', e.target.value)}
            />
          </label>

          <div className="grid">
            <label>
              Service Name
              <input
                value={request.serviceName}
                onChange={(e) => updateField('serviceName', e.target.value)}
              />
            </label>
            <label>
              Ticket Type
              <input
                value={request.ticketType}
                onChange={(e) => updateField('ticketType', e.target.value)}
              />
            </label>
            <label>
              Environment
              <input
                value={request.environment}
                onChange={(e) => updateField('environment', e.target.value)}
              />
            </label>
          </div>

          <div className="json-block">
            <div className="json-title">Outgoing JSON</div>
            <pre>{requestJson}</pre>
          </div>

          {error ? <div className="error-box">{error}</div> : null}
        </form>

        <section className="panel">
          <div className="panel-head">
            <h2>Response</h2>
          </div>

          {response ? (
            <>
              <div className="cards">
                <article className="metric">
                  <span>Predicted root cause</span>
                  <strong>{response.predictedRootCause}</strong>
                </article>
                <article className="metric">
                  <span>Confidence</span>
                  <strong>{response.confidence}%</strong>
                </article>
              </div>

              <div className="json-block">
                <div className="json-title">Returned JSON</div>
                <pre>{responseJson}</pre>
              </div>

              <div className="json-block">
                <div className="json-title">Recommended steps</div>
                <ul>
                  {response.recommendedSteps?.map((step) => (
                    <li key={step}>{step}</li>
                  ))}
                </ul>
              </div>
            </>
          ) : (
            <div className="empty-state">Send a request to see the backend response here.</div>
          )}
        </section>
      </section>
    </main>
  );
}
