import { useState } from "react";
import AdminLogsTab from "./AdminLogsTab";
import AdminPointsTab from "./AdminPointsTab";
import AdminProductsTab from "./AdminProductsTab";
import AdminReportsTab from "./AdminReportsTab";
import AdminUsersTab from "./AdminUsersTab";

const TABS = [
  { key: "users", label: "회원", Component: AdminUsersTab },
  { key: "products", label: "상품", Component: AdminProductsTab },
  { key: "reports", label: "신고", Component: AdminReportsTab },
  { key: "points", label: "포인트", Component: AdminPointsTab },
  { key: "logs", label: "로그", Component: AdminLogsTab },
];

export default function AdminPage() {
  const [active, setActive] = useState("users");
  const ActiveComponent = TABS.find((t) => t.key === active).Component;

  return (
    <div>
      <h1 className="page-title">관리자</h1>
      <div className="tabs">
        {TABS.map((t) => (
          <button
            key={t.key}
            type="button"
            className={`tab ${active === t.key ? "active" : ""}`}
            onClick={() => setActive(t.key)}
          >
            {t.label}
          </button>
        ))}
      </div>
      <ActiveComponent />
    </div>
  );
}
