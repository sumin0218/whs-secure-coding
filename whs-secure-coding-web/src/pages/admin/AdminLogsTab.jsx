import { useEffect, useState } from "react";
import { listLogs } from "../../api/admin";

export default function AdminLogsTab() {
  const [page, setPage] = useState({ content: [] });
  const [error, setError] = useState(null);

  useEffect(() => {
    listLogs()
      .then(setPage)
      .catch((err) => setError(err.message));
  }, []);

  return (
    <div>
      {error && <p className="error-text">{error}</p>}
      <table className="table">
        <thead>
          <tr>
            <th>ID</th>
            <th>관리자</th>
            <th>액션</th>
            <th>대상</th>
            <th>상세</th>
            <th>일시</th>
          </tr>
        </thead>
        <tbody>
          {page.content.map((l) => (
            <tr key={l.id}>
              <td>{l.id}</td>
              <td>#{l.adminId}</td>
              <td>{l.actionType}</td>
              <td>
                {l.targetType} #{l.targetId}
              </td>
              <td>{l.detail}</td>
              <td>{new Date(l.createdAt).toLocaleString()}</td>
            </tr>
          ))}
        </tbody>
      </table>
    </div>
  );
}
