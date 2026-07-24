import { useEffect, useState } from "react";
import { listReports, markReportHandled } from "../../api/admin";

export default function AdminReportsTab() {
  const [page, setPage] = useState({ content: [] });
  const [error, setError] = useState(null);

  const load = async () => {
    try {
      setPage(await listReports());
    } catch (err) {
      setError(err.message);
    }
  };

  useEffect(() => {
    load();
  }, []);

  const handle = async (id) => {
    try {
      await markReportHandled(id);
      load();
    } catch (err) {
      setError(err.message);
    }
  };

  return (
    <div>
      {error && <p className="error-text">{error}</p>}
      <table className="table">
        <thead>
          <tr>
            <th>ID</th>
            <th>신고자</th>
            <th>대상</th>
            <th>사유</th>
            <th>처리</th>
            <th></th>
          </tr>
        </thead>
        <tbody>
          {page.content.map((r) => (
            <tr key={r.id}>
              <td>{r.id}</td>
              <td>#{r.reporterId}</td>
              <td>
                {r.targetType} #{r.targetId}
              </td>
              <td>{r.reason}</td>
              <td>{r.handled ? "처리됨" : "대기"}</td>
              <td>
                {!r.handled && (
                  <button type="button" className="btn btn-sm" onClick={() => handle(r.id)}>
                    처리 완료
                  </button>
                )}
              </td>
            </tr>
          ))}
        </tbody>
      </table>
    </div>
  );
}
