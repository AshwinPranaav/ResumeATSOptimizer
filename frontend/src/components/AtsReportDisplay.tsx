import type { AtsReport } from '../api/types';

interface AtsReportDisplayProps {
    report: AtsReport;
}

export function AtsReportDisplay({ report }: AtsReportDisplayProps) {
    // Determine score color based on performance
    const getScoreColor = (score: number) => {
        if (score >= 80) return '#28a745'; // Green
        if (score >= 50) return '#ffc107'; // Yellow
        return '#dc3545'; // Red
    };

    return (
        <div style={{ marginTop: '30px', padding: '20px', border: '1px solid #e0e0e0', borderRadius: '8px', backgroundColor: '#fff' }}>
            
            {/* Header / Score Section */}
            <div style={{ display: 'flex', alignItems: 'center', gap: '20px', borderBottom: '2px solid #f0f0f0', paddingBottom: '15px', marginBottom: '20px' }}>
                <div style={{ 
                    width: '80px', height: '80px', borderRadius: '50%', 
                    border: `5px solid ${getScoreColor(report.atsScore)}`,
                    display: 'flex', alignItems: 'center', justifyContent: 'center',
                    fontSize: '24px', fontWeight: 'bold', color: getScoreColor(report.atsScore)
                }}>
                    {report.atsScore}
                </div>
                <div>
                    <h2 style={{ margin: 0 }}>ATS Analysis Complete</h2>
                    <p style={{ margin: '5px 0 0 0', color: '#666' }}>Based on structural layout and keyword matching.</p>
                </div>
            </div>

            {/* Missing Keywords Grid */}
            <div style={{ marginBottom: '20px' }}>
                <h3 style={{ color: '#333' }}>Missing Keywords</h3>
                {report.missingKeywords.length > 0 ? (
                    <div style={{ display: 'flex', flexWrap: 'wrap', gap: '8px' }}>
                        {report.missingKeywords.map((keyword, index) => (
                            <span key={index} style={{ background: '#ffebee', color: '#c62828', padding: '5px 10px', borderRadius: '15px', fontSize: '14px' }}>
                                {keyword}
                            </span>
                        ))}
                    </div>
                ) : (
                    <p style={{ color: 'green' }}>✓ Excellent! No critical keywords missing.</p>
                )}
            </div>

            {/* Two-Column Layout for Issues and Suggestions */}
            <div style={{ display: 'flex', gap: '20px' }}>
                
                {/* Formatting Issues */}
                <div style={{ flex: 1, background: '#fff3cd', padding: '15px', borderRadius: '5px' }}>
                    <h3 style={{ margin: '0 0 10px 0', color: '#856404' }}>Formatting Issues</h3>
                    <ul style={{ margin: 0, paddingLeft: '20px', color: '#856404' }}>
                        {report.formattingIssues.length > 0 ? (
                            report.formattingIssues.map((issue, index) => <li key={index}>{issue}</li>)
                        ) : (
                            <li>No structural formatting issues detected.</li>
                        )}
                    </ul>
                </div>

                {/* Actionable Suggestions */}
                <div style={{ flex: 1, background: '#d1ecf1', padding: '15px', borderRadius: '5px' }}>
                    <h3 style={{ margin: '0 0 10px 0', color: '#0c5460' }}>Actionable Suggestions</h3>
                    <ul style={{ margin: 0, paddingLeft: '20px', color: '#0c5460' }}>
                        {report.actionableSuggestions.length > 0 ? (
                            report.actionableSuggestions.map((suggestion, index) => <li key={index}>{suggestion}</li>)
                        ) : (
                            <li>Resume is highly optimized.</li>
                        )}
                    </ul>
                </div>
            </div>
        </div>
    );
}