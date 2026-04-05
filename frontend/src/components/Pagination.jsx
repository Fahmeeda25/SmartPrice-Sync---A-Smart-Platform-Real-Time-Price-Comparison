export default function Pagination({ page, totalPages, onPageChange }) {
  if (totalPages <= 1) return null;

  return (
    <div className="mt-8 flex flex-wrap items-center justify-center gap-3">
      <button disabled={page === 0} onClick={() => onPageChange(page - 1)} className="rounded-full border px-4 py-2 disabled:opacity-50">Previous</button>
      <span className="rounded-full bg-white px-4 py-2 shadow-soft">Page {page + 1} of {totalPages}</span>
      <button disabled={page + 1 >= totalPages} onClick={() => onPageChange(page + 1)} className="rounded-full border px-4 py-2 disabled:opacity-50">Next</button>
    </div>
  );
}
