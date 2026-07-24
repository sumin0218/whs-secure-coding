import { useState } from "react";
import { createReport } from "../api/reports";

export default function ReportButton({ targetType, targetId }) {
  const [open, setOpen] = useState(false);
  const [reason, setReason] = useState("");
  const [status, setStatus] = useState(null);
  const [submitting, setSubmitting] = useState(false);

  const submit = async (e) => {
    e.preventDefault();
    setStatus(null);
    setSubmitting(true);
    try {
      await createReport({ targetType, targetId, reason });
      setStatus({ ok: true, message: "신고가 접수되었습니다." });
      setReason("");
      setOpen(false);
    } catch (err) {
      setStatus({ ok: false, message: err.message });
    } finally {
      setSubmitting(false);
    }
  };

  return (
    <div>
      {!open && (
        <button type="button" className="btn btn-sm btn-danger" onClick={() => setOpen(true)}>
          신고하기
        </button>
      )}
      {open && (
        <form onSubmit={submit} className="stack" style={{ marginTop: 8 }}>
          <textarea
            className="input"
            rows={3}
            placeholder="신고 사유를 입력하세요"
            value={reason}
            onChange={(e) => setReason(e.target.value)}
            required
          />
          <div className="row">
            <button type="submit" className="btn btn-danger btn-sm" disabled={submitting}>
              신고 제출
            </button>
            <button type="button" className="btn btn-sm" onClick={() => setOpen(false)}>
              취소
            </button>
          </div>
        </form>
      )}
      {status && <p className={status.ok ? "help-text" : "error-text"}>{status.message}</p>}
    </div>
  );
}
