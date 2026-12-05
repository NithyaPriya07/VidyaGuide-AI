import React, { useEffect, useRef, useState } from 'react';
import { Bot, Send, Trash2, Sparkles, User, AlertCircle } from 'lucide-react';
import axiosClient from '../api/axiosClient';
import { useAuth } from '../context/AuthContext';

const STARTER_PROMPTS = [
  'How can I make my resume stronger for my target role?',
  'What portfolio project should I build next based on my current skills?',
  'Create a 2-week technical interview preparation plan for me.',
  'How do I overcome being a fresher when applying to software roles?',
];

export default function MentorPage() {
  const { user } = useAuth();
  const [messages, setMessages] = useState([]);
  const [input, setInput] = useState('');
  const [sending, setSending] = useState(false);
  const [error, setError] = useState('');
  const endRef = useRef(null);

  const loadHistory = async () => {
    try {
      const res = await axiosClient.get('/mentor/history?sessionId=default');
      setMessages(res.data.data || []);
    } catch {
      // Ignore
    }
  };

  useEffect(() => {
    loadHistory();
  }, []);

  useEffect(() => {
    endRef.current?.scrollIntoView({ behavior: 'smooth' });
  }, [messages, sending]);

  const sendMessage = async (textToSend) => {
    const content = (textToSend ?? input).trim();
    if (!content || sending) return;

    setError('');
    setInput('');
    const optimisticUser = { id: `temp-${Date.now()}`, sender: 'USER', message: content };
    setMessages((prev) => [...prev, optimisticUser]);
    setSending(true);

    try {
      const res = await axiosClient.post('/mentor/chat', {
        sessionId: 'default',
        message: content,
        topic: user?.targetJobRole || 'Career Mentorship',
      });
      setMessages((prev) => [...prev, res.data.data]);
    } catch (err) {
      setError(err.response?.data?.message || 'AI Mentor failed to respond. Ensure GEMINI_API_KEY is configured.');
    } finally {
      setSending(false);
    }
  };

  const handleClear = async () => {
    await axiosClient.delete('/mentor/history?sessionId=default');
    setMessages([]);
  };

  return (
    <div className="flex h-[calc(100vh-140px)] flex-col gap-4">
      {/* Header */}
      <div className="glass-card flex flex-wrap items-center justify-between gap-4 p-5">
        <div className="flex items-center gap-3">
          <div className="gradient-navy flex h-11 w-11 items-center justify-center rounded-xl text-white shadow">
            <Bot className="h-6 w-6" />
          </div>
          <div>
            <h1 className="text-xl font-bold text-navy-900">AI Career Mentor</h1>
            <p className="text-xs text-slate-500">
              Personalized mentorship using your profile, skills, resume score, and target role ({user?.targetJobRole || 'Career Explorer'}).
            </p>
          </div>
        </div>

        <button
          type="button"
          onClick={handleClear}
          className="inline-flex items-center gap-1.5 rounded-xl border border-slate-200 bg-white px-3.5 py-2 text-xs font-semibold text-slate-600 hover:border-rose-300 hover:text-rose-600"
        >
          <Trash2 className="h-3.5 w-3.5" /> Clear Chat
        </button>
      </div>

      {error && (
        <div className="flex items-center gap-2 rounded-xl border border-rose-200 bg-rose-50 px-4 py-3 text-sm text-rose-700">
          <AlertCircle className="h-4 w-4 shrink-0" />
          <span>{error}</span>
        </div>
      )}

      {/* Chat Thread */}
      <div className="glass-card flex-1 overflow-y-auto p-5 space-y-4">
        {messages.length === 0 ? (
          <div className="flex h-full flex-col items-center justify-center text-center">
            <Sparkles className="h-10 w-10 text-royal-600" />
            <h2 className="mt-3 text-lg font-bold text-navy-900">Ask Your Personal AI Career Mentor</h2>
            <p className="mt-1 max-w-md text-sm text-slate-500">
              Get tailored guidance on resume improvements, project ideas, learning paths, and interview preparation.
            </p>
            <div className="mt-6 grid max-w-2xl gap-2.5 sm:grid-cols-2">
              {STARTER_PROMPTS.map((q) => (
                <button
                  key={q}
                  type="button"
                  onClick={() => sendMessage(q)}
                  className="rounded-xl border border-slate-200 bg-ice-50 p-3.5 text-left text-xs font-medium text-navy-900 transition hover:border-royal-500 hover:bg-ice-100"
                >
                  {q}
                </button>
              ))}
            </div>
          </div>
        ) : (
          messages.map((m) => {
            const isUser = m.sender === 'USER';
            return (
              <div key={m.id} className={`flex gap-3 ${isUser ? 'justify-end' : 'justify-start'}`}>
                {!isUser && (
                  <div className="gradient-navy flex h-8 w-8 shrink-0 items-center justify-center rounded-lg text-white">
                    <Bot className="h-4 w-4" />
                  </div>
                )}
                <div
                  className={`max-w-2xl whitespace-pre-wrap rounded-2xl px-4 py-3 text-sm leading-relaxed ${
                    isUser
                      ? 'gradient-navy text-white shadow'
                      : 'border border-slate-200 bg-white text-slate-800 shadow-sm'
                  }`}
                >
                  {m.message}
                </div>
                {isUser && (
                  <div className="flex h-8 w-8 shrink-0 items-center justify-center rounded-lg bg-ice-100 text-royal-600">
                    <User className="h-4 w-4" />
                  </div>
                )}
              </div>
            );
          })
        )}
        {sending && (
          <div className="flex items-center gap-2 text-xs font-medium text-indigo-600">
            <Bot className="h-4 w-4 animate-bounce" /> VidyaGuide AI is thinking...
          </div>
        )}
        <div ref={endRef} />
      </div>

      {/* Input Box */}
      <form
        onSubmit={(e) => {
          e.preventDefault();
          sendMessage();
        }}
        className="glass-card flex items-center gap-3 p-3"
      >
        <input
          type="text"
          value={input}
          onChange={(e) => setInput(e.target.value)}
          placeholder="Ask about career planning, resume tips, coding interviews, or projects..."
          className="flex-1 rounded-xl border border-slate-200 bg-white px-4 py-3 text-sm text-navy-900 outline-none focus:border-royal-500"
        />
        <button
          type="submit"
          disabled={sending || !input.trim()}
          className="gradient-navy inline-flex items-center gap-2 rounded-xl px-5 py-3 text-sm font-semibold text-white shadow hover:opacity-95 disabled:opacity-60"
        >
          <Send className="h-4 w-4" /> Send
        </button>
      </form>
    </div>
  );
}
