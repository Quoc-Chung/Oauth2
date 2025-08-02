import { useEffect } from "react";
import { useNavigate } from "react-router-dom";

const Oauth2Success = () => {
  const navigate = useNavigate();

  useEffect(() => {
    // Lấy token từ URL
    const params = new URLSearchParams(window.location.search);
    const token = params.get("token");

    if (token) {
   
      fetch("http://localhost:8080/api/auth/me", {
        method: "GET",
        headers: {
          Authorization: `Bearer ${token}`,
        },
      })
        .then((res) => res.json())
        .then((data) => {
          localStorage.setItem("token", token);
          localStorage.setItem("user", JSON.stringify(data));
          navigate("/"); 
        })
        .catch((err) => {
          console.error(err);
          alert("Xác thực thất bại");
          navigate("/login");
        });
    } else {
      alert("Không tìm thấy token");
      navigate("/login");
    }
  }, [navigate]);

  return (
    <div className="flex items-center justify-center min-h-screen">
      <h2>Đang xử lý đăng nhập...</h2>
    </div>
  );
};

export default Oauth2Success;
