import { useEffect, useState } from "react";
import { Link, useNavigate, useParams } from "react-router-dom";
import { API_BASE } from "../api/client";
import { deleteProduct, getProduct } from "../api/products";
import ReportButton from "../components/ReportButton";
import { useAuth } from "../context/AuthContext";

export default function ProductDetailPage() {
  const { id } = useParams();
  const { user } = useAuth();
  const navigate = useNavigate();
  const [product, setProduct] = useState(null);
  const [error, setError] = useState(null);

  useEffect(() => {
    setProduct(null);
    getProduct(id)
      .then(setProduct)
      .catch((err) => setError(err.message));
  }, [id]);

  const isOwner = user && product && user.id === product.sellerId;

  const handleDelete = async () => {
    if (!window.confirm("정말 삭제하시겠습니까?")) {
      return;
    }
    await deleteProduct(id);
    navigate("/");
  };

  if (error) {
    return <p className="error-text">{error}</p>;
  }
  if (!product) {
    return <p className="help-text">불러오는 중...</p>;
  }

  return (
    <div className="form-wide">
      {product.imageUrl && (
        <img
          src={product.imageUrl.startsWith("http") ? product.imageUrl : `${API_BASE}${product.imageUrl}`}
          alt={product.name}
          style={{ width: "100%", maxHeight: 360, objectFit: "cover", borderRadius: 8, marginBottom: 20 }}
        />
      )}
      <div className="row-between">
        <h1 className="page-title" style={{ marginBottom: 4 }}>
          {product.name}
        </h1>
        {product.status === "BLOCKED" && <span className="badge badge-danger">차단됨</span>}
      </div>
      <p style={{ fontSize: 20, fontWeight: 600, color: "var(--color-point)" }}>
        {product.price.toLocaleString()}P
      </p>
      <p style={{ whiteSpace: "pre-wrap" }}>{product.description}</p>

      <div className="row" style={{ marginTop: 20 }}>
        {isOwner ? (
          <>
            <Link className="btn" to={`/products/${id}/edit`}>
              수정
            </Link>
            <button type="button" className="btn btn-danger" onClick={handleDelete}>
              삭제
            </button>
          </>
        ) : (
          user && <ReportButton targetType="PRODUCT" targetId={product.id} />
        )}
      </div>
    </div>
  );
}
