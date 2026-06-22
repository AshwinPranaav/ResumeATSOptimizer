import { useState } from 'react';
import { ModelSelector } from './components/ModelSelector';
import { AtsClient } from './api/atsClient';
import type { OptimizeResponse } from './api/types';
import { ResumeUploader } from './components/ResumeUploader';
import { AtsReportDisplay } from './components/AtsReportDisplay';
import { downloadBase64File } from './utils/downloadUtils';

type UiState = 'IDLE' | 'UPLOADING' | 'PROCESSING' | 'COMPLETED' | 'ERROR';

function App() {
    // --- 1. Form State ---
    const [resumeFile, setResumeFile] = useState<File | null>(null);
    const [resumeText, setResumeText] = useState<string>('');
    const [jobDescription, setJobDescription] = useState<string>('');
    const [modelName, setModelName] = useState<string>('');
    const [generateDocument, setGenerateDocument] = useState<boolean>(false);
    const [targetFormat, setTargetFormat] = useState<"PDF" | "DOCX">("PDF");

    // --- 2. Execution State ---
    // const [isProcessing, setIsProcessing] = useState<boolean>(false);
    const [uiState, setUiState] = useState<UiState>('IDLE');
    const [error, setError] = useState<string | null>(null);
    const [result, setResult] = useState<OptimizeResponse | null>(null);

    // --- 3. Submission Handler ---
    const handleOptimize = async () => {
        if (!resumeFile && !resumeText.trim()) {
            setError("Please upload a file or paste a resume to optimize.");
            return;
        }

        // setIsProcessing(true);
        setUiState('UPLOADING');
        setError(null);
        setResult(null);

        try {
            const trackingId = await AtsClient.submitOptimizationJob({
                resumeFile,
                resumeText,
                jobDescription,
                modelName,
                generateDocument,
                targetFormat: generateDocument ? targetFormat : undefined
            });
            setUiState('PROCESSING');
            pollStatus(trackingId);
        } catch (err: any) {
            console.error(err);
            setUiState('ERROR');
            setError(err.response?.data?.message || "Failed to submit optimization request.");
        }
    };

    const pollStatus = async (trackingId: string) => {
        try {
            const { status, data } = await AtsClient.checkJobStatus(trackingId);

            if (status === 'COMPLETED' && data) {
                // The AI finished! Show the results.
                setResult(data);
                setUiState('COMPLETED');
            } else if (status === 'PROCESSING') {
                // Still working... Wait 3 seconds and ask again.
                setTimeout(() => pollStatus(trackingId), 3000);
            }
        } catch (err: any) {
            console.error(err);
            setUiState('ERROR');
            // If the worker threw an exception, our Spring Boot API will return a 500 error, which falls into this catch block.
            setError("The AI optimization failed or timed out. Please try again.");
        }
    };

    const LoadingSpinner = () => (
        <div style={{ textAlign: 'center', margin: '40px 0', padding: '20px', background: '#f8f9fa', borderRadius: '8px' }}>
            <div style={{
                display: 'inline-block',
                width: '40px', height: '40px',
                border: '4px solid #f3f3f3', borderTop: '4px solid #007bff',
                borderRadius: '50%', animation: 'spin 1s linear infinite'
            }} />
            <style>
                {`@keyframes spin { 0% { transform: rotate(0deg); } 100% { transform: rotate(360deg); } }`}
            </style>
            <h3 style={{ color: '#007bff', marginTop: '15px' }}>
                {uiState === 'UPLOADING' ? 'Uploading to Server...' : 'Analyzing Resume...'}
            </h3>
            <p style={{ color: '#666' }}>
                {uiState === 'UPLOADING' 
                    ? 'Transferring document data.' 
                    : 'The AI is evaluating structural layout and matching keywords in the background.'}
            </p>
        </div>
    );

    return (
        <div style={{ maxWidth: '800px', margin: '0 auto', padding: '20px', fontFamily: 'sans-serif' }}>
            <h1>ATS Resume Optimizer</h1>

            {/* --- The Dynamic Configuration --- */}
            <div style={{ marginBottom: '20px', padding: '15px', border: '1px solid #ccc', borderRadius: '5px' }}>
                <ModelSelector value={modelName} onChange={setModelName} />
                
                <div style={{ marginTop: '15px' }}>
                    <label>
                        <input 
                            type="checkbox" 
                            checked={generateDocument} 
                            onChange={(e) => setGenerateDocument(e.target.checked)} 
                        />
                        Generate Downloadable Document
                    </label>

                    {generateDocument && (
                        <select 
                            style={{ marginLeft: '10px' }}
                            value={targetFormat} 
                            onChange={(e) => setTargetFormat(e.target.value as "PDF" | "DOCX")}
                        >
                            <option value="PDF">PDF File</option>
                            <option value="DOCX">Word Document</option>
                        </select>
                    )}
                </div>
            </div>

            {/* --- The Input Fields --- */}
            <div style={{ display: 'flex', gap: '20px', marginBottom: '20px' }}>
                <div style={{ flex: 1 }}>
                    <ResumeUploader 
                        file={resumeFile} 
                        text={resumeText} 
                        onFileChange={setResumeFile} 
                        onTextChange={setResumeText} 
                    />
                </div>
                <div style={{ flex: 1 }}>
                    <label><strong>Job Description (Optional):</strong></label><br/>
                    <textarea 
                        rows={13} 
                        style={{ width: '100%', boxSizing: 'border-box' }} 
                        value={jobDescription} 
                        onChange={(e) => setJobDescription(e.target.value)} 
                        placeholder="Paste the target job description here..." 
                    />
                </div>
            </div>

            {/* --- Action Bar --- */}
            {(uiState === 'IDLE' || uiState === 'COMPLETED' || uiState === 'ERROR') && (
                <button 
                    onClick={handleOptimize} 
                    style={{ padding: '12px 24px', fontSize: '18px', backgroundColor: '#28a745', color: '#fff', border: 'none', borderRadius: '5px', cursor: 'pointer', width: '100%', fontWeight: 'bold' }}
                >
                    {uiState === 'COMPLETED' || uiState === 'ERROR' ? '🔄 Optimize Another' : '🚀 Optimize Resume'}
                </button>
            )}

            {/* --- Loading State --- */}
            {(uiState === 'UPLOADING' || uiState === 'PROCESSING') && <LoadingSpinner />}

            {/* --- Error Display --- */}
            {uiState === 'ERROR' && error && (
                <div style={{ color: 'red', marginTop: '20px', padding: '10px', border: '1px solid red', backgroundColor: '#ffe6e6', borderRadius: '5px' }}>
                    <strong>Error: </strong> {error}
                </div>
            )}

            {/* --- Results Section --- */}
            {uiState === 'COMPLETED' && result && (
                <div>
                    <AtsReportDisplay report={result.report} />

                    {/* Download Button */}
                    {result.documentBase64 && result.extension && (
                        <div style={{ marginTop: '20px', textAlign: 'center' }}>
                            <button 
                                onClick={() => downloadBase64File(result.documentBase64!, result.extension!)}
                                style={{
                                    padding: '12px 24px', 
                                    fontSize: '16px', 
                                    backgroundColor: '#007bff', 
                                    color: 'white', 
                                    border: 'none', 
                                    borderRadius: '5px',
                                    cursor: 'pointer',
                                    fontWeight: 'bold'
                                }}
                            >
                                ⬇ Download Optimized {result.extension.toUpperCase()}
                            </button>
                        </div>
                    )}
                </div>
            )}
        </div>
    );
}

export default App;