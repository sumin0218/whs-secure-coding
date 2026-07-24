import { NavLink, useNavigate } from "react-router-dom";
import { useAuth } from "../context/AuthContext";

const linkClass = ({ isActive }) => (isActive ? "active" : "");

export default function Navbar() {
  const { user, logout } = useAuth();
  const navigate = useNavigate();

  const handleLogout = async () => {
    await logout();
    navigate("/login");
  };

  return (
    <header className="navbar">
      <div className="container navbar-inner">
        <NavLink to="/" className="navbar-brand">
          Tiny Market
        </NavLink>
        <nav className="navbar-links">
          <NavLink to="/" end className={linkClass}>
            상품
          </NavLink>
          {user && (
            <NavLink to="/chat" className={linkClass}>
              채팅
            </NavLink>
          )}
          {user && (
            <NavLink to="/mypage" className={linkClass}>
              마이페이지
            </NavLink>
          )}
          {user?.role === "ADMIN" && (
            <NavLink to="/admin" className={linkClass}>
              관리자
            </NavLink>
          )}
          {user ? (
            <button type="button" className="btn btn-sm" onClick={handleLogout}>
              로그아웃
            </button>
          ) : (
            <NavLink to="/login" className={linkClass}>
              로그인
            </NavLink>
          )}
        </nav>
      </div>
    </header>
  );
}
