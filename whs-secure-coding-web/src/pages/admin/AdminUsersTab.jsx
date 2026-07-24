import { useEffect, useState } from "react";
import { listUsers, updateUserStatus } from "../../api/admin";

export default function AdminUsersTab() {
  const [q, setQ] = useState("");
  const [page, setPage] = useState({ content: [] });
  const [error, setError] = useState(null);

  const load = async () => {
    try {
      setPage(await listUsers({ q: q || undefined }));
    } catch (err) {
      setError(err.message);
    }
  };

  useEffect(() => {
    load();
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, []);

  const handleStatus = async (id, status) => {
    try {
      await updateUserStatus(id, status);
      load();
    } catch (err) {
      setError(err.message);
    }
  };

  return (
    <div>
      <form
        onSubmit={(e) => {
          e.preventDefault();
          load();
        }}
        className="row"
        style={{ marginBottom: 16 }}
      >
        <input className="input" style={{ maxWidth: 240 }} placeholder="아이디 검색" value={q} onChange={(e) => setQ(e.target.value)} />
        <button className="btn btn-sm" type="submit">
          검색
        </button>
      </form>
      {error && <p className="error-text">{error}</p>}
      <table className="table">
        <thead>
          <tr>
            <th>ID</th>
            <th>아이디</th>
            <th>닉네임</th>
            <th>포인트</th>
            <th>역할</th>
            <th>상태</th>
            <th></th>
          </tr>
        </thead>
        <tbody>
          {page.content.map((u) => (
            <tr key={u.id}>
              <td>{u.id}</td>
              <td>{u.username}</td>
              <td>{u.nickname}</td>
              <td>{u.points.toLocaleString()}</td>
              <td>{u.role}</td>
              <td>{u.status}</td>
              <td>
                <div className="row">
                  <button type="button" className="btn btn-sm" onClick={() => handleStatus(u.id, "ACTIVE")}>
                    활성
                  </button>
                  <button type="button" className="btn btn-sm" onClick={() => handleStatus(u.id, "DORMANT")}>
                    휴면
                  </button>
                  <button type="button" className="btn btn-sm btn-danger" onClick={() => handleStatus(u.id, "WITHDRAWN")}>
                    탈퇴
                  </button>
                </div>
              </td>
            </tr>
          ))}
        </tbody>
      </table>
    </div>
  );
}
