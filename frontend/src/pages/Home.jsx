import { useEffect, useState } from "react";
import { Link, useNavigate } from "react-router-dom";
import api, { errorMessage } from "../api/axios.js";
import ProductCard from "../components/ProductCard.jsx";

export default function Home() {
  const [featured, setFeatured] = useState([]);
  const [categories, setCategories] = useState([]);
  const [search, setSearch] = useState("");
  const [error, setError] = useState("");
  const navigate = useNavigate();

  useEffect(() => {
    api.get("/products").then((r) => setFeatured(r.data.slice(0, 4))).catch((e) => setError(errorMessage(e)));
    api.get("/products/categories").then((r) => setCategories(r.data)).catch(() => {});
  }, []);

  const handleSearch = (e) => {
    e.preventDefault();
    navigate(`/products?search=${encodeURIComponent(search.trim())}`);
  };

  return (
    <>
      <section className="hero">
        <div className="container">
          <h1>Everything you need,<br />delivered to your door.</h1>
          <p>Discover electronics, fashion, home essentials and more at great prices.</p>
          <form className="hero-search" onSubmit={handleSearch}>
            <input value={search} onChange={(e) => setSearch(e.target.value)} placeholder="Search for products..." />
            <button className="btn btn-primary" type="submit">Search</button>
          </form>
        </div>
      </section>

      <div className="container page">
        {categories.length > 0 && (
          <section>
            <h2 className="section-title">Shop by category</h2>
            <div className="chips">
              {categories.map((c) => (
                <Link key={c} to={`/products?category=${encodeURIComponent(c)}`} className="chip">{c}</Link>
              ))}
            </div>
          </section>
        )}

        <section className="mt-lg">
          <div className="row-between">
            <h2 className="section-title">Latest products</h2>
            <Link to="/products" className="link">View all →</Link>
          </div>
          {error && <p className="alert alert-error">{error}</p>}
          <div className="grid">
            {featured.map((p) => <ProductCard key={p.id} product={p} />)}
          </div>
        </section>
      </div>
    </>
  );
}
