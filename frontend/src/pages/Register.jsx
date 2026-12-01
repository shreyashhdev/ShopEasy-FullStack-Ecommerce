import { useState } from "react";
import { Link, useNavigate } from "react-router-dom";
import { errorMessage } from "../api/axios.js";
import { useAuth } from "../context/AuthContext.jsx";

export default function Register() {
  const { register } = useAuth();
  const navigate = useNavigate();
  const [form, setForm] = useState({ name: "", email: "", password: "", confirm: "" });
  const [error, setError] = useState("");
  const [loading, setLoading] = useState(false);

  const onChange = (e) => setForm({ ...form, [e.target.name]: e.target.value });

  const onSubmit = async (e) => {
    e.preventDefault();
    setError("");
    if (form.password.length < 6) return setError("Password must be at least 6 characters");
    if (form.password !== form.confirm) return setError("Passwords do not match");
    setLoading(true);
    try {
      await register(form.name, form.email, form.password);
      navigate("/", { replace: true });
    } catch (err) {
      setError(errorMessage(err));
    } finally {
      setLoading(false);
    }
  };

  return (
    <div className="container page">
      <form className="card form-card" onSubmit={onSubmit}>
        <h2>Create your account</h2>
        <p className="muted">It takes less than a minute</p>
        {error && <p className="alert alert-error">{error}</p>}
        <label>Full name
          <input name="name" value={form.name} onChange={onChange} required autoComplete="name" />
        </label>
        <label>Email
          <input type="email" name="email" value={form.email} onChange={onChange} required autoComplete="email" />
        </label>
        <label>Password
          <input type="password" name="password" value={form.password} onChange={onChange} required autoComplete="new-password" />
        </label>
        <label>Confirm password
          <input type="password" name="confirm" value={form.confirm} onChange={onChange} required autoComplete="new-password" />
        </label>
        <button className="btn btn-primary btn-block" disabled={loading}>{loading ? "Creating..." : "Sign up"}</button>
        <p className="muted center-text">Already registered? <Link to="/login" className="link">Login</Link></p>
      </form>
    </div>
  );
}
