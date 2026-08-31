export function Loading() { return <div className="rounded-xl border border-dashed border-stone-300 bg-white p-9 text-center text-slate-600">Loading…</div>; }
export function ErrorState({ message }: { message: string }) { return <div className="rounded-xl bg-red-50 p-5 text-center text-red-700">{message}</div>; }
export function EmptyState({ title, body }: { title: string; body: string }) { return <div className="rounded-xl border border-dashed border-stone-300 bg-white p-9 text-center"><h3 className="font-bold">{title}</h3><p className="mt-2 text-slate-500">{body}</p></div>; }
