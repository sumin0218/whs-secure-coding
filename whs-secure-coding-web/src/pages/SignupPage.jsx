import { useState } from "react";
import { Link, useNavigate } from "react-router-dom";
import { useAuth } from "../context/AuthContext";

export default function SignupPage() {
  const { signup } = useAuth();
  const navigate = useNavigate();
  const [form, setForm] = useState({ username: "", password: "", nickname: "" });
  const [error, setError] = useState(null);
  const [success, setSuccess] = useState(false);
  const [submitting, setSubmitting] = useState(false);

  const handleChange = (e) => setForm({ ...form, [e.target.name]: e.target.value });

  const handleSubmit = async (e) => {
    e.preventDefault();
    setError(null);
    setSubmitting(true);
    try {
      await signup(form);
      setSuccess(true);
      setTimeout(() => navigate("/login"), 1200);
    } catch (err) {
      setError(err.message);
    } finally {
      setSubmitting(false);
    }
  };

  return (
    <div className="form">
      <h1 className="page-title">회원가입</h1>
      <form onSubmit={handleSubmit} className="stack">
        <div className="field">
          <label htmlFor="username">아이디</label>
          <input
            id="username"
            name="username"
            className="input"
            value={form.username}
            onChange={handleChange}
            required
            pattern="[a-zA-Z0-9_]{4,20}"
            title="영문/숫자/밑줄(_) 4~20자"
            autoFocus
          />
        </div>
        <div className="field">
          <label htmlFor="nickname">닉네임</label>
          <input
            id="nickname"
            name="nickname"
            className="input"
            value={form.nickname}
            onChange={handleChange}
            required
            maxLength={30}
          />
        </div>
        <div className="field">
          <label htmlFor="password">비밀번호</label>
          <input
            id="password"
            name="password"
            type="password"
            className="input"
            value={form.password}
            onChange={handleChange}
            required
            minLength={8}
          />
          <p className="help-text">8자 이상</p>
        </div>
        {error && <p className="error-text">{error}</p>}
        {success && <p className="help-text">가입 완료! 로그인 페이지로 이동합니다...</p>}
        <button type="submit" className="btn btn-primary btn-block" disabled={submitting}>
          {submitting ? "가입 중..." : "회원가입"}
        </button>
      </form>
      <p className="help-text" style={{ marginTop: 16 }}>
        이미 계정이 있으신가요? <Link to="/login">로그인</Link>
      </p>
    </div>
  );
}
