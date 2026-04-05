export default function VoiceSearchButton({ onTranscript }) {
  const handleVoiceSearch = () => {
    const SpeechRecognition = window.SpeechRecognition || window.webkitSpeechRecognition;
    if (!SpeechRecognition) {
      window.alert('Speech recognition is not supported in this browser.');
      return;
    }
    const recognition = new SpeechRecognition();
    recognition.lang = 'en-IN';
    recognition.start();
    recognition.onresult = (event) => {
      onTranscript(event.results[0][0].transcript);
    };
  };

  return (
    <button
      type="button"
      onClick={handleVoiceSearch}
      className="rounded-full bg-teal px-4 py-3 text-sm font-bold text-white shadow-soft transition hover:-translate-y-0.5"
    >
      Voice Search
    </button>
  );
}
