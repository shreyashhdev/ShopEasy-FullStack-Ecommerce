import { useState } from "react";
import { Link, useLocation, useNavigate } from "react-router-dom";
import { errorMessage } from "../api/axios.js";
import { useAuth } from "../context/AuthContext.jsx";

export default function Login() {
  const { login } = useAuth();
  const navigate = useNavigate();
  const location = useLocation();
  const redirectTo = location.state?.from?.pathname || "/";
  const [form, setForm] = useState({ email: "", password: "" });
  const [error, setError] = useState("");
  const [loading, setLoading] = useState(false);

  const onChange = (e) => setForm({ ...form, [e.target.name]: e.target.value });

  const onSubmit = async (e) => {
    e.preventDefault();
    setError("");
    setLoading(true);
    try {
      await login(form.email, form.password);
      navigate(redirectTo, { replace: true });
    } catch (err) {
      setError(errorMessage(err));
    } finally {
      setLoading(false);
    }
  };

  return (
    <div className="container page">
      <form className="card form-card" onSubmit={onSubmit}>
        <h2>Welcome back</h2>
        <p className="muted">Log in to your account</p>
        {error && <p className="alert alert-error">{error}</p>}
        <label>Email
          <input type="email" name="email" value={form.email} onChange={onChange} required autoComplete="email" />
        </label>
        <label>Password
          <input type="password" name="password" value={form.password} onChange={onChange} required autoComplete="current-password" />
        </label>
        <button className="btn btn-primary btn-block" disabled={loading}>{loading ? "Logging in..." : "Login"}</button>
        <p className="muted center-text">New here? <Link to="/register" className="link">Create an account</Link></p>
      </form>
    </div>
  );
}
