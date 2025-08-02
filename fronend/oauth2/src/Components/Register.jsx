import React, { useState } from "react";

const Register = () => {
  const [form, setForm] = useState({
    name: "",
    email: "",
    password: "",
    confirmPassword: "",
    image: "",
    provider: "base",
    
  });

  const handleChange = (e) =>
    setForm({ ...form, [e.target.name]: e.target.value });

  const handleSubmit = async (e) => {
    e.preventDefault();

    if (form.password !== form.confirmPassword) {
      alert("❌ Mật khẩu xác nhận không khớp!");
      return;
    }

    try {
      const payload = {
        name: form.name,
        email: form.email,
        password: form.password,
        image: form.image,
        provider: "base",
      };

      const res = await fetch("http://localhost:8080/api/auth/register", {
        method: "POST",
        headers: { "Content-Type": "application/json" },
        body: JSON.stringify(payload),
      });

      const data = await res.json();
      console.log("DU LIEU " , data); 

      if (res.ok) {
        alert("✅ Đăng ký thành công!");
        window.location.href = "/login";
      } else {
        alert(`❌ ${data.message || "Đăng ký thất bại!"}`);
      }
    } catch (err) {
      console.error("Lỗi khi đăng ký:", err);
      alert("⚠️ Lỗi kết nối tới máy chủ.");
    }
  };

  return (
    <div className="flex items-center justify-center min-h-screen bg-green-50">
      <div className="p-8 bg-white rounded shadow-md w-96">
        <h2 className="mb-6 text-xl font-bold text-center">Đăng ký</h2>
        <form onSubmit={handleSubmit}>
          <input
            className="w-full px-4 py-2 mb-4 border rounded"
            type="text"
            name="name"
            placeholder="Họ tên"
            value={form.name}
            onChange={handleChange}
            required
          />
          <input
            className="w-full px-4 py-2 mb-4 border rounded"
            type="email"
            name="email"
            placeholder="Email"
            value={form.email}
            onChange={handleChange}
            required
          />
          <input
            className="w-full px-4 py-2 mb-4 border rounded"
            type="password"
            name="password"
            placeholder="Mật khẩu"
            value={form.password}
            onChange={handleChange}
            required
          />
          <input
            className="w-full px-4 py-2 mb-4 border rounded"
            type="password"
            name="confirmPassword"
            placeholder="Xác nhận mật khẩu"
            value={form.confirmPassword}
            onChange={handleChange}
            required
          />
          <input
            className="w-full px-4 py-2 mb-4 border rounded"
            type="text"
            name="image"
            placeholder="Link ảnh đại diện (tuỳ chọn)"
            value={form.image}
            onChange={handleChange}
          />
          <button className="w-full py-2 text-white bg-green-500 rounded hover:bg-green-600">
            Đăng ký
          </button>
        </form>
      </div>
    </div>
  );
};

export default Register;
