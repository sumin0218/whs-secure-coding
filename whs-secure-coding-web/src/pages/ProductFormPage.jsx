import { useEffect, useState } from "react";
import { useNavigate, useParams } from "react-router-dom";
import { createProduct, getProduct, updateProduct, uploadProductImage } from "../api/products";

export default function ProductFormPage({ mode }) {
  const { id } = useParams();
  const navigate = useNavigate();
  const [form, setForm] = useState({ name: "", price: "", description: "", imageUrl: "" });
  const [uploading, setUploading] = useState(false);
  const [error, setError] = useState(null);
  const [submitting, setSubmitting] = useState(false);

  useEffect(() => {
    if (mode === "edit" && id) {
      getProduct(id).then((p) =>
        setForm({ name: p.name, price: p.price, description: p.description || "", imageUrl: p.imageUrl || "" })
      );
    }
  }, [mode, id]);

  const handleChange = (e) => setForm({ ...form, [e.target.name]: e.target.value });

  const handleFile = async (e) => {
    const file = e.target.files[0];
    if (!file) {
      return;
    }
    setUploading(true);
    setError(null);
    try {
      const res = await uploadProductImage(file);
      setForm((f) => ({ ...f, imageUrl: res.imageUrl }));
    } catch (err) {
      setError(err.message);
    } finally {
      setUploading(false);
    }
  };

  const handleSubmit = async (e) => {
    e.preventDefault();
    setError(null);
    setSubmitting(true);
    try {
      const payload = { ...form, price: Number(form.price) };
      if (mode === "create") {
        const created = await createProduct(payload);
        navigate(`/products/${created.id}`);
      } else {
        await updateProduct(id, payload);
        navigate(`/products/${id}`);
      }
    } catch (err) {
      setError(err.message);
    } finally {
      setSubmitting(false);
    }
  };

  return (
    <div className="form">
      <h1 className="page-title">{mode === "create" ? "상품 등록" : "상품 수정"}</h1>
      <form onSubmit={handleSubmit} className="stack">
        <div className="field">
          <label htmlFor="name">상품명</label>
          <input
            id="name"
            name="name"
            className="input"
            value={form.name}
            onChange={handleChange}
            required
            maxLength={100}
          />
        </div>
        <div className="field">
          <label htmlFor="price">가격</label>
          <input
            id="price"
            name="price"
            type="number"
            min="1"
            className="input"
            value={form.price}
            onChange={handleChange}
            required
          />
        </div>
        <div className="field">
          <label htmlFor="description">설명</label>
          <textarea
            id="description"
            name="description"
            className="input"
            rows={5}
            value={form.description}
            onChange={handleChange}
            maxLength={2000}
          />
        </div>
        <div className="field">
          <label htmlFor="image">사진</label>
          <input id="image" type="file" accept="image/png,image/jpeg,image/webp" onChange={handleFile} />
          {uploading && <p className="help-text">업로드 중...</p>}
          {form.imageUrl && <p className="help-text">업로드됨: {form.imageUrl}</p>}
        </div>
        {error && <p className="error-text">{error}</p>}
        <button type="submit" className="btn btn-primary" disabled={submitting || uploading}>
          {mode === "create" ? "등록" : "저장"}
        </button>
      </form>
    </div>
  );
}
