import { useState } from 'react';
import { Link, useNavigate } from 'react-router-dom';
import { useAuth } from '../context/AuthContext';

export default function RegisterPage() {
  const { register } = useAuth();
  const navigate = useNavigate();
  const [form, setForm] = useState({ fullName: '', email: '', password: '' });
  const [error, setError] = useState('');

  const handleSubmit = async (event) => {
    event.preventDefault();
    try {
      await register(form);
      navigate('/');
    } catch (err) {
      setError(err.response?.data?.message || 'Registration failed');
    }
  };

  return (
    <main className="mx-auto max-w-lg px-4 py-14">
      <form onSubmit={handleSubmit} className="rounded-[2rem] bg-white p-8 shadow-soft">
        <h1 className="font-display text-4xl font-extrabold">Register</h1>
        <div className="mt-6 space-y-4">
          <input className="w-full rounded-2xl border px-4 py-3" placeholder="Full name" value={form.fullName} onChange={(e) => setForm((current) => ({ ...current, fullName: e.target.value }))} />
          <input className="w-full rounded-2xl border px-4 py-3" placeholder="Email" value={form.email} onChange={(e) => setForm((current) => ({ ...current, email: e.target.value }))} />
          <input className="w-full rounded-2xl border px-4 py-3" placeholder="Password" type="password" value={form.password} onChange={(e) => setForm((current) => ({ ...current, password: e.target.value }))} />
        </div>
        {error && <p className="mt-4 text-sm text-red-500">{error}</p>}
        <button className="mt-6 w-full rounded-full bg-coral px-5 py-3 font-bold text-white">Create account</button>
        <p className="mt-4 text-sm text-slate-500">Already registered? <Link to="/login" className="text-coral">Sign in</Link></p>
      </form>
    </main>
  );
}
