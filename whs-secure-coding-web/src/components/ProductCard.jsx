import { Link } from "react-router-dom";

export default function ProductCard({ product }) {
  return (
    <Link to={`/products/${product.id}`} className="product-card">
      <div className="thumb" />
      <div>{product.name}</div>
    </Link>
  );
}
