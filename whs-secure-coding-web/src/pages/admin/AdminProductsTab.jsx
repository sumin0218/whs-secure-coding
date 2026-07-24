import { useEffect, useState } from "react";
import { deleteAdminProduct, listAdminProducts, updateProductStatus } from "../../api/admin";

export default function AdminProductsTab() {
  const [keyword, setKeyword] = useState("");
  const [page, setPage] = useState({ content: [] });
  const [error, setError] = useState(null);

  const load = async () => {
    try {
      setPage(await listAdminProducts({ keyword: keyword || undefined }));
    } catch (err) {
      setError(err.message);
    }
  };

  useEffect(() => {
    load();
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, []);

  const toggleStatus = async (p) => {
    try {
      await updateProductStatus(p.id, p.status === "BLOCKED" ? "ON_SALE" : "BLOCKED");
      load();
    } catch (err) {
      setError(err.message);
    }
  };

  const remove = async (id) => {
    if (!window.confirm("삭제하시겠습니까?")) {
      return;
    }
    try {
      await deleteAdminProduct(id);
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
        <input
          className="input"
          style={{ maxWidth: 240 }}
          placeholder="상품명 검색"
          value={keyword}
          onChange={(e) => setKeyword(e.target.value)}
        />
        <button className="btn btn-sm" type="submit">
          검색
        </button>
      </form>
      {error && <p className="error-text">{error}</p>}
      <table className="table">
        <thead>
          <tr>
            <th>ID</th>
            <th>이름</th>
            <th>가격</th>
            <th>판매자</th>
            <th>상태</th>
            <th></th>
          </tr>
        </thead>
        <tbody>
          {page.content.map((p) => (
            <tr key={p.id}>
              <td>{p.id}</td>
              <td>{p.name}</td>
              <td>{p.price.toLocaleString()}</td>
              <td>#{p.sellerId}</td>
              <td>{p.status}</td>
              <td>
                <div className="row">
                  <button type="button" className="btn btn-sm" onClick={() => toggleStatus(p)}>
                    {p.status === "BLOCKED" ? "차단해제" : "차단"}
                  </button>
                  <button type="button" className="btn btn-sm btn-danger" onClick={() => remove(p.id)}>
                    삭제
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
