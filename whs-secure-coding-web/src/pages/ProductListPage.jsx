import { useEffect, useState } from "react";
import { Link } from "react-router-dom";
import ProductCard from "../components/ProductCard";
import { listProducts } from "../api/products";
import { useAuth } from "../context/AuthContext";

export default function ProductListPage() {
  const { user } = useAuth();
  const [keyword, setKeyword] = useState("");
  const [minPrice, setMinPrice] = useState("");
  const [maxPrice, setMaxPrice] = useState("");
  const [page, setPage] = useState({ content: [], totalPages: 0, number: 0 });
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState(null);

  const search = async (pageNumber = 0) => {
    setLoading(true);
    setError(null);
    try {
      const data = await listProducts({
        keyword: keyword || undefined,
        minPrice: minPrice || undefined,
        maxPrice: maxPrice || undefined,
        page: pageNumber,
      });
      setPage(data);
    } catch (err) {
      setError(err.message);
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    search(0);
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, []);

  const handleSubmit = (e) => {
    e.preventDefault();
    search(0);
  };

  return (
    <div>
      <div className="row-between" style={{ marginBottom: 20 }}>
        <h1 className="page-title" style={{ marginBottom: 0 }}>
          상품
        </h1>
        {user && (
          <Link to="/products/new" className="btn btn-primary">
            상품 등록
          </Link>
        )}
      </div>

      <form onSubmit={handleSubmit} className="row" style={{ marginBottom: 24, flexWrap: "wrap" }}>
        <input
          className="input"
          style={{ maxWidth: 240 }}
          placeholder="검색어"
          value={keyword}
          onChange={(e) => setKeyword(e.target.value)}
        />
        <input
          className="input"
          style={{ maxWidth: 140 }}
          type="number"
          placeholder="최소 가격"
          value={minPrice}
          onChange={(e) => setMinPrice(e.target.value)}
        />
        <input
          className="input"
          style={{ maxWidth: 140 }}
          type="number"
          placeholder="최대 가격"
          value={maxPrice}
          onChange={(e) => setMaxPrice(e.target.value)}
        />
        <button type="submit" className="btn">
          검색
        </button>
      </form>

      {loading && <p className="help-text">불러오는 중...</p>}
      {error && <p className="error-text">{error}</p>}
      {!loading && page.content.length === 0 && <div className="empty-state">등록된 상품이 없습니다.</div>}

      <div className="grid">
        {page.content.map((p) => (
          <ProductCard key={p.id} product={p} />
        ))}
      </div>

      {page.totalPages > 1 && (
        <div className="row" style={{ marginTop: 24, justifyContent: "center" }}>
          <button className="btn btn-sm" disabled={page.number === 0} onClick={() => search(page.number - 1)}>
            이전
          </button>
          <span className="help-text">
            {page.number + 1} / {page.totalPages}
          </span>
          <button
            className="btn btn-sm"
            disabled={page.number + 1 >= page.totalPages}
            onClick={() => search(page.number + 1)}
          >
            다음
          </button>
        </div>
      )}
    </div>
  );
}
