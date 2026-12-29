import { Component } from 'react';

export class ErrorBoundary extends Component {
  constructor(props) {
    super(props);
    this.state = { hasError: false, message: '' };
  }

  static getDerivedStateFromError(error) {
    return { hasError: true, message: error?.message || 'Unexpected display error.' };
  }

  render() {
    if (this.state.hasError) {
      return (
        <div className="center-screen">
          <div className="card card-highlight" style={{ maxWidth: 460 }}>
            <h1 className="section-title text-crimson">Portal Recovery Mode</h1>
            <p className="text-muted text-sm break-words">{this.state.message}</p>
            <button
              type="button"
              className="btn btn-primary"
              onClick={() => window.location.reload()}
            >
              Reload Portal
            </button>
          </div>
        </div>
      );
    }
    return this.props.children;
  }
}
