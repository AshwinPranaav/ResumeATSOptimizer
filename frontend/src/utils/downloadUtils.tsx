/**
 * Decodes a Base64 string and triggers a browser download.
 * * @param base64Data The raw Base64 string from the backend
 * @param extension The file extension (e.g., 'pdf' or 'docx')
 * @param fileName The desired name of the downloaded file
 */
export const downloadBase64File = (base64Data: string, extension: string, fileName: string = 'Optimized_Resume') => {
    try {
        // 1. Decode Base64 string to a raw string of characters
        const byteCharacters = atob(base64Data);
        
        // 2. Convert string characters to an array of byte numbers
        const byteNumbers = new Array(byteCharacters.length);
        for (let i = 0; i < byteCharacters.length; i++) {
            byteNumbers[i] = byteCharacters.charCodeAt(i);
        }
        
        // 3. Create a typed array (binary data)
        const byteArray = new Uint8Array(byteNumbers);
        
        // 4. Determine the correct MIME type
        const mimeType = extension.toLowerCase() === 'pdf' 
            ? 'application/pdf' 
            : 'application/vnd.openxmlformats-officedocument.wordprocessingml.document';
            
        // 5. Create a Blob from the binary data
        const blob = new Blob([byteArray], { type: mimeType });
        
        // 6. Create a temporary Object URL
        const url = window.URL.createObjectURL(blob);
        
        // 7. Create a hidden anchor tag and programmatically click it
        const a = document.createElement('a');
        a.href = url;
        a.download = `${fileName}.${extension.toLowerCase()}`;
        document.body.appendChild(a);
        a.click();
        
        // 8. Cleanup
        document.body.removeChild(a);
        window.URL.revokeObjectURL(url);
    } catch (error) {
        console.error("Failed to decode and download the file", error);
        alert("There was an error processing the document download.");
    }
};