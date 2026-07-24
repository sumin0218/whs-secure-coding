import { useState } from "react";
import { chargePoints, deductPoints } from "../../api/admin";

export default function AdminPointsTab() {
  const [form, setForm] = useState({ userId: "", amount: "" });
  const [status, setStatus] = useState(null);

  const act = async (action) => {
    setStatus(null);
    try {
      const fn = action === "charge" ? chargePoints : deductPoints;
      const res = await fn(Number(form.userId), Number(form.amount));
      setStatus({ ok: true, message: `완료. 잔액: ${res.balanceAfter.toLocaleString()}P` });
    } catch (err) {
      setStatus({ ok: false, message: err.message });
    }
  };

  return (
    <div className="form">
      <div className="field">
        <label htmlFor="userId">유저 ID</label>
        <input
          id="userId"
          className="input"
          type="number"
          value={form.userId}
          onChange={(e) => setForm({ ...form, userId: e.target.value })}
        />
      </div>
      <div className="field">
        <label htmlFor="amount">금액</label>
        <input
          id="amount"
          className="input"
          type="number"
          value={form.amount}
          onChange={(e) => setForm({ ...form, amount: e.target.value })}
        />
      </div>
      <div className="row">
        <button type="button" className="btn btn-primary" onClick={() => act("charge")}>
          충전
        </button>
        <button type="button" className="btn btn-danger" onClick={() => act("deduct")}>
          차감
        </button>
      </div>
      {status && <p className={status.ok ? "help-text" : "error-text"}>{status.message}</p>}
    </div>
  );
}
