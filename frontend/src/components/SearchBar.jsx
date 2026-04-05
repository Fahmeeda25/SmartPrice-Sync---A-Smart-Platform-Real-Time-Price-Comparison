import VoiceSearchButton from './VoiceSearchButton';

export default function SearchBar({ value, onChange, onSubmit }) {
  return (
    <form onSubmit={onSubmit} className="flex flex-col gap-4 rounded-[2rem] bg-white p-4 shadow-soft lg:flex-row lg:items-center">
      <input
        value={value}
        onChange={(event) => onChange(event.target.value)}
        placeholder="Search phones, laptops, fashion, appliances..."
        className="min-w-0 flex-1 rounded-2xl border border-slate-200 px-5 py-4 text-lg outline-none transition focus:border-coral"
      />
      <div className="flex gap-3">
        <VoiceSearchButton onTranscript={onChange} />
        <button type="submit" className="rounded-full bg-coral px-6 py-3 font-bold text-white">Search</button>
      </div>
    </form>
  );
}
