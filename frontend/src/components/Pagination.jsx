const Pagination = ({ page, totalPages, onPageChange }) => {
  return (
    <div className="mt-4 flex justify-center items-center space-x-2">
      <button disabled={page <= 1} onClick={() => onPageChange(page - 1)}>Prev</button>
      <span>Page {page} of {totalPages}</span>
      <button disabled={page >= totalPages} onClick={() => onPageChange(page + 1)}>Next</button>
    </div>
  );
};

export default Pagination;
