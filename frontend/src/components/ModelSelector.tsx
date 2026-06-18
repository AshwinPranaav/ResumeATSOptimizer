import { useState, useEffect } from 'react';
import { AtsClient } from '../api/atsClient';
import type { LlmModel } from '../api/types';

interface ModelSelectorProps {
    value: string;
    onChange: (modelName: string) => void;
}

export function ModelSelector({ value, onChange }: ModelSelectorProps) {
    const [models, setModels] = useState<LlmModel[]>([]);
    const [loading, setLoading] = useState<boolean>(true);
    const [error, setError] = useState<string | null>(null);

    useEffect(() => {
        // Fetch models when the component mounts
        const fetchModels = async () => {
            try {
                const data = await AtsClient.getModels();
                setModels(data);
                
                // Auto-select the first model if the current value is empty and models exist
                if (data.length > 0 && !value) {
                    onChange(data[0].name);
                }
            } catch (err) {
                console.error("Failed to load models", err);
                setError("Could not connect to AI engine.");
            } finally {
                setLoading(false);
            }
        };

        fetchModels();
    }, []); // Empty dependency array means this runs exactly once on mount

    if (loading) return <div>Loading AI models...</div>;
    if (error) return <div style={{ color: 'red' }}>{error}</div>;
    if (models.length === 0) return <div>No AI models available. Please check your system configuration.</div>;

    return (
        <div>
            <label htmlFor="model-select"><strong>Select AI Model: </strong></label>
            <select 
                id="model-select" 
                value={value} 
                onChange={(e) => onChange(e.target.value)}
            >
                {models.map((model) => (
                    <option key={model.name} value={model.name}>
                        {model.name} ({model.provider})
                    </option>
                ))}
            </select>
        </div>
    );
}