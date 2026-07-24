import { useEffect, useState } from "react";
import { Link } from "react-router-dom";
import { getMyPoints, transferPoints } from "../api/points";
import { myProducts } from "../api/products";
import { changePassword, updateProfile } from "../api/users";
import { useAuth } from "../context/AuthContext";

export default function MyPage() {
  const { user, refreshUser } = useAuth();
  const [bio, setBio] = useState(user?.bio || "");
  const [profileStatus, setProfileStatus] = useState(null);

  const [pwForm, setPwForm] = useState({ currentPassword: "", newPassword: "" });
  const [pwStatus, setPwStatus] = useState(null);

  const [products, setProducts] = useState({ content: [] });
  const [points, setPoints] = useState(null);
  const [transferForm, setTransferForm] = useState({ toUserId: "", amount: "" });
  const [transferStatus, setTransferStatus] = useState(null);

  useEffect(() => {
    myProducts()
      .then(setProducts)
      .catch(() => {});
    getMyPoints()
      .then(setPoints)
      .catch(() => {});
  }, []);

  useEffect(() => {
    setBio(user?.bio || "");
  }, [user]);

  const submitProfile = async (e) => {
    e.preventDefault();
    setProfileStatus(null);
    try {
      await updateProfile(bio);
      await refreshUser();
      setProfileStatus({ ok: true, message: "저장되었습니다." });
    } catch (err) {
      setProfileStatus({ ok: false, message: err.message });
    }
  };

  const submitPassword = async (e) => {
    e.preventDefault();
    setPwStatus(null);
    try {
      await changePassword(pwForm.currentPassword, pwForm.newPassword);
      setPwStatus({ ok: true, message: "비밀번호가 변경되었습니다." });
      setPwForm({ currentPassword: "", newPassword: "" });
    } catch (err) {
      setPwStatus({ ok: false, message: err.message });
    }
  };

  const submitTransfer = async (e) => {
    e.preventDefault();
    setTransferStatus(null);
    try {
      await transferPoints(Number(transferForm.toUserId), Number(transferForm.amount));
      setTransferStatus({ ok: true, message: "송금되었습니다." });
      setTransferForm({ toUserId: "", amount: "" });
      const pts = await getMyPoints();
      setPoints(pts);
    } catch (err) {
      setTransferStatus({ ok: false, message: err.message });
    }
  };

  if (!user) {
    return null;
  }

  return (
    <div className="stack" style={{ gap: 32 }}>
      <h1 className="page-title" style={{ marginBottom: 0 }}>
        마이페이지
      </h1>

      <section className="card">
        <h2>프로필</h2>
        <p className="help-text">아이디: {user.username}</p>
        <p className="help-text">닉네임: {user.nickname}</p>
        <form onSubmit={submitProfile} className="stack" style={{ maxWidth: 480 }}>
          <div className="field">
            <label htmlFor="bio">소개글</label>
            <textarea
              id="bio"
              className="input"
              rows={3}
              value={bio}
              onChange={(e) => setBio(e.target.value)}
              maxLength={500}
            />
          </div>
          {profileStatus && (
            <p className={profileStatus.ok ? "help-text" : "error-text"}>{profileStatus.message}</p>
          )}
          <button type="submit" className="btn">
            저장
          </button>
        </form>
      </section>

      <section className="card">
        <h2>비밀번호 변경</h2>
        <form onSubmit={submitPassword} className="stack" style={{ maxWidth: 480 }}>
          <div className="field">
            <label htmlFor="currentPassword">현재 비밀번호</label>
            <input
              id="currentPassword"
              type="password"
              className="input"
              value={pwForm.currentPassword}
              onChange={(e) => setPwForm({ ...pwForm, currentPassword: e.target.value })}
              required
            />
          </div>
          <div className="field">
            <label htmlFor="newPassword">새 비밀번호</label>
            <input
              id="newPassword"
              type="password"
              className="input"
              value={pwForm.newPassword}
              onChange={(e) => setPwForm({ ...pwForm, newPassword: e.target.value })}
              required
              minLength={8}
            />
          </div>
          {pwStatus && <p className={pwStatus.ok ? "help-text" : "error-text"}>{pwStatus.message}</p>}
          <button type="submit" className="btn">
            변경
          </button>
        </form>
      </section>

      <section className="card">
        <h2>포인트</h2>
        <p style={{ fontSize: 24, fontWeight: 700, color: "var(--color-point)" }}>
          {points ? points.balance.toLocaleString() : "-"}P
        </p>
        <form onSubmit={submitTransfer} className="row" style={{ marginBottom: 16, flexWrap: "wrap" }}>
          <input
            className="input"
            style={{ maxWidth: 140 }}
            type="number"
            placeholder="받는 사람 ID"
            value={transferForm.toUserId}
            onChange={(e) => setTransferForm({ ...transferForm, toUserId: e.target.value })}
            required
          />
          <input
            className="input"
            style={{ maxWidth: 140 }}
            type="number"
            placeholder="금액"
            value={transferForm.amount}
            onChange={(e) => setTransferForm({ ...transferForm, amount: e.target.value })}
            required
          />
          <button type="submit" className="btn btn-primary">
            송금
          </button>
        </form>
        {transferStatus && (
          <p className={transferStatus.ok ? "help-text" : "error-text"}>{transferStatus.message}</p>
        )}

        <h3 style={{ fontSize: 14, color: "var(--color-text-secondary)" }}>거래 내역</h3>
        <table className="table">
          <thead>
            <tr>
              <th>종류</th>
              <th>금액</th>
              <th>잔액</th>
              <th>일시</th>
            </tr>
          </thead>
          <tbody>
            {points?.transactions?.content?.map((t) => (
              <tr key={t.id}>
                <td>{t.type}</td>
                <td>{t.amount.toLocaleString()}</td>
                <td>{t.balanceAfter.toLocaleString()}</td>
                <td>{new Date(t.createdAt).toLocaleString()}</td>
              </tr>
            ))}
          </tbody>
        </table>
      </section>

      <section className="card">
        <h2>내 상품</h2>
        {products.content.length === 0 && <p className="help-text">등록한 상품이 없습니다.</p>}
        <div className="stack">
          {products.content.map((p) => (
            <div key={p.id} className="row-between">
              <Link to={`/products/${p.id}`}>{p.name}</Link>
              <span className="help-text">{p.status}</span>
            </div>
          ))}
        </div>
      </section>
    </div>
  );
}
