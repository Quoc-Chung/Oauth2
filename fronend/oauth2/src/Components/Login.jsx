import React, { useState } from "react";
import { useNavigate } from "react-router-dom";
const Login = () => {
  const [email, setEmail] = useState("");
  const [password, setPassword] = useState("");
  const navigate = useNavigate();

  const googleLogin = () => {
    window.location.href = "http://localhost:8080/oauth2/authorization/google";
  };

  const facebookLogin = () => {
    window.location.href = "http://localhost:8080/oauth2/authorization/facebook";
  };

  const gitHubLogin = () => {
    window.location.href = "http://localhost:8080/oauth2/authorization/github";
  };

  const handleSubmit = async (e) => {
    e.preventDefault();

    try {
      const res = await fetch("http://localhost:8080/api/auth/login", {
        method: "POST",
        headers: { "Content-Type": "application/json" },
        body: JSON.stringify({ email, password }),
      });

      if (res.ok) {
        const data = await res.json();
        localStorage.setItem("token", data.token);
        localStorage.setItem("user", JSON.stringify(data.user)); 

        window.location.href = "/";
      } else {
        alert("Đăng nhập thất bại");
      }
    } catch (err) {
      console.error(err);
      alert("Lỗi kết nối");
    }
  };

  return (
    <div className="flex items-center justify-center min-h-screen bg-blue-50">
      <div className="p-8 bg-white rounded shadow-md w-96">
        <h2 className="mb-6 text-xl font-bold text-center">Đăng nhập</h2>

        <form onSubmit={handleSubmit}>
          <input
            className="w-full px-4 py-2 mb-4 border rounded"
            type="email"
            placeholder="Email"
            value={email}
            onChange={(e) => setEmail(e.target.value)}
            required
          />
          <input
            className="w-full px-4 py-2 mb-4 border rounded"
            type="password"
            placeholder="Mật khẩu"
            value={password}
            onChange={(e) => setPassword(e.target.value)}
            required
          />
          <button className="w-full py-2 text-white bg-blue-500 rounded hover:bg-blue-600">
            Đăng nhập
          </button>
        </form>
        
        <div className="flex gap-12 mt-4"> 
          <p> Bạn chưa có tài khoản ?</p>
          <button onClick={() => navigate("/register")} className="text-blue-500 hover:underline"> 
            <a  className="text-blue-500 hover:underline" />
              Đăng ký ngay
          </button>
        </div>
        

        <div className="mt-6 space-y-2">
          <button
            onClick={googleLogin}
            className="w-full py-2 text-white bg-red-500 rounded"
          >
            Đăng nhập với Google
          </button>
          <button
            onClick={facebookLogin}
            className="w-full py-2 text-white bg-blue-700 rounded"
          >
            Đăng nhập với Facebook
          </button>


          <button
            onClick={gitHubLogin}
            className="w-full py-2 text-white bg-gray-700 rounded"
          >
            Đăng nhập với gitHub
          </button>
        </div>
      </div>
    </div>
  );
};

export default Login;
