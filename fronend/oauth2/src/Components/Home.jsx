import { useEffect, useState } from "react";
import { useNavigate } from "react-router-dom"; // 👈 dùng để điều hướng

const Home = () => {
  const [user, setUser] = useState(null);
  const navigate = useNavigate(); // 👈 khởi tạo điều hướng

  useEffect(() => {
    const storedUser = localStorage.getItem("user");

    
    if (storedUser) {
      setUser(JSON.parse(storedUser));
    }
  }, []);

  console.log("USER HIEN TAI LA : ", user)

  const handleLogout = () => {
    localStorage.removeItem("user");        
    localStorage.removeItem("token");       
    navigate("/login");                    
  };

  return (
    <div className="flex flex-col items-center justify-center min-h-screen bg-gray-100">
      <div className="w-full max-w-sm p-8 text-center bg-white rounded shadow-md">
        <img
          src={user?.picture || "https://img.icons8.com/ios-filled/100/000000/user.png"}
          alt="Avatar"
          className="w-24 h-24 mx-auto mb-4 rounded-full"
        />
        <h2 className="text-2xl font-semibold text-gray-800">
          {user?.name || "Chào mừng!"}
        </h2>
        <p className="text-gray-600">{user?.email || "Chưa có email"}</p>

        <button
          onClick={handleLogout}
          className="px-4 py-2 mt-6 text-white bg-red-500 rounded shadow hover:bg-red-600"
        >
          Đăng xuất
        </button>
      </div>
    </div>
  );
};

export default Home;
