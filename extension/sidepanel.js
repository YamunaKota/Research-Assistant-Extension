// Run when side panel loads
document.addEventListener('DOMContentLoaded', () => {

    // Load saved notes from storage
    chrome.storage.local.get(['researchNotes'], function (result) {
        if (result.researchNotes) {
            document.getElementById('notesArea').value = result.researchNotes;
        }
    });

    // Button listeners
    document.getElementById('summarizeBtn')
        .addEventListener('click', summarizeText);

    document.getElementById('saveNotesBtn')
        .addEventListener('click', saveNotes);
});


// 🔹 SUMMARIZE FUNCTION
async function summarizeText() {
    try {
        // 1. Get active tab
        const [tab] = await chrome.tabs.query({
            active: true,
            currentWindow: true
        });

        // 2. Extract selected text from page
        const [{ result }] = await chrome.scripting.executeScript({
            target: { tabId: tab.id },
            function: () => window.getSelection().toString()
        });

        // 3. If no text selected
        if (!result) {
            showResult('Please select some text first');
            return;
        }

        // 4. Show loading message
        showResult("Summarizing...");

        // 5. Send request to backend
        const response = await fetch('http://localhost:8080/api/research/process', {
            method: 'POST',
            headers: {
                'Content-Type': 'application/json'
            },
            body: JSON.stringify({
                content: result,
                operation: 'summarize'
            })
        });

        // 6. Handle API errors
        if (!response.ok) {
            throw new Error(`API Error: ${response.status}`);
        }

        // 7. Get response as text
        const text = await response.text();

        // 8. Format output (newline → line break)
        showResult(text.replace(/\n/g, '<br>'));

    } catch (error) {
        // 9. Show error
        showResult('Error: ' + error.message);
    }
}
async function saveNotes() {
    const notes = document.getElementById("notesArea").value;

    chrome.storage.local.set({ researchNotes: notes }, () => {
        showResult("Notes saved successfully!");
    });
}   
function showResult(content) {
    document.getElementById('results').innerHTML =
        `<div class="result-item"><div class="result-content">${content}</div></div>`;
}