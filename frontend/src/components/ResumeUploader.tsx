import { useState, useRef, type DragEvent, type ChangeEvent } from 'react';

interface ResumeUploaderProps {
    file: File | null;
    text: string;
    onFileChange: (file: File | null) => void;
    onTextChange: (text: string) => void;
}

export function ResumeUploader({ file, text, onFileChange, onTextChange }: ResumeUploaderProps) {
    const [isDragging, setIsDragging] = useState(false);
    const [mode, setMode] = useState<'upload' | 'text'>('upload');
    const fileInputRef = useRef<HTMLInputElement>(null);

    // --- Drag and Drop Handlers ---
    const handleDragOver = (e: DragEvent<HTMLDivElement>) => {
        e.preventDefault();
        setIsDragging(true);
    };

    const handleDragLeave = (e: DragEvent<HTMLDivElement>) => {
        e.preventDefault();
        setIsDragging(false);
    };

    const handleDrop = (e: DragEvent<HTMLDivElement>) => {
        e.preventDefault();
        setIsDragging(false);
        if (e.dataTransfer.files && e.dataTransfer.files.length > 0) {
            validateAndSetFile(e.dataTransfer.files[0]);
        }
    };

    const handleFileInput = (e: ChangeEvent<HTMLInputElement>) => {
        if (e.target.files && e.target.files.length > 0) {
            validateAndSetFile(e.target.files[0]);
        }
    };

    const validateAndSetFile = (selectedFile: File) => {
        const validTypes = ['application/pdf', 'application/vnd.openxmlformats-officedocument.wordprocessingml.document'];
        if (validTypes.includes(selectedFile.type) || selectedFile.name.endsWith('.pdf') || selectedFile.name.endsWith('.docx')) {
            onFileChange(selectedFile);
            onTextChange(''); // Clear text if a file is selected
        } else {
            alert("Please upload a valid PDF or DOCX file.");
        }
    };

    return (
        <div style={{ border: '1px solid #ccc', padding: '15px', borderRadius: '5px' }}>
            <div style={{ display: 'flex', justifyContent: 'space-between', marginBottom: '10px' }}>
                <strong>Resume Input</strong>
                <div>
                    <button 
                        onClick={() => setMode('upload')} 
                        style={{ fontWeight: mode === 'upload' ? 'bold' : 'normal', marginRight: '10px' }}
                    >
                        Upload File
                    </button>
                    <button 
                        onClick={() => setMode('text')} 
                        style={{ fontWeight: mode === 'text' ? 'bold' : 'normal' }}
                    >
                        Paste Text
                    </button>
                </div>
            </div>

            {mode === 'upload' ? (
                <div 
                    onDragOver={handleDragOver}
                    onDragLeave={handleDragLeave}
                    onDrop={handleDrop}
                    onClick={() => fileInputRef.current?.click()}
                    style={{
                        border: `2px dashed ${isDragging ? '#007bff' : '#aaa'}`,
                        backgroundColor: isDragging ? '#e9f5ff' : '#fafafa',
                        padding: '40px',
                        textAlign: 'center',
                        cursor: 'pointer',
                        borderRadius: '5px',
                        transition: 'all 0.2s ease'
                    }}
                >
                    <input 
                        type="file" 
                        ref={fileInputRef} 
                        onChange={handleFileInput} 
                        accept=".pdf,.docx" 
                        style={{ display: 'none' }} 
                    />
                    {file ? (
                        <div style={{ color: 'green', fontWeight: 'bold' }}>
                            ✓ Selected: {file.name}
                            <button 
                                onClick={(e) => { e.stopPropagation(); onFileChange(null); }}
                                style={{ marginLeft: '10px', fontSize: '12px' }}
                            >
                                Remove
                            </button>
                        </div>
                    ) : (
                        <div style={{ color: '#555' }}>
                            <p style={{ margin: 0 }}>Drag & Drop your resume here</p>
                            <p style={{ margin: '5px 0 0 0', fontSize: '12px' }}>or click to browse (PDF, DOCX)</p>
                        </div>
                    )}
                </div>
            ) : (
                <textarea 
                    rows={10} 
                    style={{ width: '100%', boxSizing: 'border-box' }} 
                    value={text} 
                    onChange={(e) => {
                        onTextChange(e.target.value);
                        onFileChange(null); // Clear file if they start typing
                    }} 
                    placeholder="Paste your raw resume text here..." 
                />
            )}
        </div>
    );
}