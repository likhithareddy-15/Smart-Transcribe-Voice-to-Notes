const state = {
  recordedBlob: null,
  recordedFile: null,
  isRecording: false,
  mediaRecorder: null,
};

const statusText = document.getElementById('statusText');
const fileInput = document.getElementById('audioInput');
const recordBtn = document.getElementById('recordBtn');
const submitBtn = document.getElementById('submitBtn');
const transcriptArea = document.getElementById('transcriptArea');
const copyBtn = document.getElementById('copyTextBtn');
const downloadBtn = document.getElementById('downloadTextBtn');
const languageSelect = document.getElementById('languageSelect');
const dropZone = document.getElementById('dropZone');

function setStatus(message, isError = false) {
  statusText.textContent = message;
  statusText.classList.toggle('status-error', isError);
}

function resetRecordingState() {
  state.recordedBlob = null;
  state.recordedFile = null;
  submitBtn.disabled = false;
}

async function startRecording() {
  try {
    const stream = await navigator.mediaDevices.getUserMedia({ audio: true });
    state.mediaRecorder = new MediaRecorder(stream);
    const chunks = [];

    state.mediaRecorder.addEventListener('dataavailable', event => {
      if (event.data.size) chunks.push(event.data);
    });

    state.mediaRecorder.addEventListener('stop', () => {
      state.recordedBlob = new Blob(chunks, { type: 'audio/webm' });
      state.recordedFile = new File([state.recordedBlob], 'recording.webm', { type: 'audio/webm' });
      setStatus('Recording complete. Ready to transcribe.');
      recordBtn.textContent = 'Record Again';
      state.isRecording = false;
      submitBtn.disabled = false;
    });

    state.mediaRecorder.start();
    state.isRecording = true;
    submitBtn.disabled = true;
    recordBtn.textContent = 'Stop Recording';
    setStatus('Recording audio... Speak clearly into your microphone.');
  } catch (error) {
    setStatus('Microphone access denied or unavailable.', true);
    console.error(error);
  }
}

function stopRecording() {
  if (state.mediaRecorder && state.mediaRecorder.state !== 'inactive') {
    state.mediaRecorder.stop();
  }
}

function updateSelectedFile(file) {
  if (!file) {
    setStatus('No audio selected yet. Upload a file or record live audio.');
    return;
  }
  state.recordedFile = file;
  setStatus(`Selected file: ${file.name}`);
}

fileInput?.addEventListener('change', event => {
  const file = event.target.files[0];
  if (file) {
    updateSelectedFile(file);
  }
});

dropZone?.addEventListener('dragover', event => {
  event.preventDefault();
  dropZone.classList.add('dragging');
});

dropZone?.addEventListener('dragleave', () => {
  dropZone.classList.remove('dragging');
});

dropZone?.addEventListener('drop', event => {
  event.preventDefault();
  dropZone.classList.remove('dragging');
  const file = event.dataTransfer.files[0];
  if (file) {
    fileInput.files = event.dataTransfer.files;
    updateSelectedFile(file);
  }
});

recordBtn?.addEventListener('click', () => {
  if (state.isRecording) {
    stopRecording();
  } else {
    startRecording();
  }
});

copyBtn?.addEventListener('click', async () => {
  const text = transcriptArea.value.trim();
  if (!text) {
    setStatus('Nothing to copy yet.', true);
    return;
  }
  try {
    await navigator.clipboard.writeText(text);
    setStatus('Transcript copied to clipboard.');
  } catch (error) {
    setStatus('Unable to copy to clipboard.', true);
    console.error(error);
  }
});

downloadBtn?.addEventListener('click', () => {
  const text = transcriptArea.value.trim();
  if (!text) {
    setStatus('Nothing to download yet.', true);
    return;
  }
  const blob = new Blob([text], { type: 'text/plain;charset=utf-8' });
  const url = URL.createObjectURL(blob);
  const anchor = document.createElement('a');
  anchor.href = url;
  anchor.download = 'transcription.txt';
  document.body.appendChild(anchor);
  anchor.click();
  anchor.remove();
  URL.revokeObjectURL(url);
  setStatus('Downloaded transcript as TXT.');
});

submitBtn?.addEventListener('click', async () => {
  const file = state.recordedFile;
  if (!file) {
    setStatus('Please upload an audio file or record a clip first.', true);
    return;
  }

  submitBtn.disabled = true;
  setStatus('Uploading audio and generating transcript...');
  transcriptArea.value = '';

  const formData = new FormData();
  formData.append('file', file);
  formData.append('language', languageSelect.value);

  try {
    const response = await fetch('/api/transcribe', {
      method: 'POST',
      body: formData,
    });

    const result = await response.json();
    if (!response.ok) {
      setStatus(result?.message || 'Transcription failed. Please try again.', true);
      submitBtn.disabled = false;
      return;
    }

    transcriptArea.value = result?.data?.text || result?.text || '';
    if (transcriptArea.value) {
      setStatus('Transcription complete. Edit or export your notes.');
    } else {
      setStatus('Transcription completed but no text returned.', true);
    }
  } catch (error) {
    setStatus('Unable to complete transcription request.', true);
    console.error(error);
  } finally {
    submitBtn.disabled = false;
  }
});

setStatus('Ready to transcribe. Upload audio or create a quick recording.');
