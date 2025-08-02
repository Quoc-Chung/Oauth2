import { Routes, Route, Navigate, useLocation } from "react-router-dom";
import Home from "./Components/Home";
import Login from "./Components/Login";
import Register from "./Components/Register";
import OAuth2Success from "./pages/Oauth2Success";

const App = () => {
  const location = useLocation();
  const token = localStorage.getItem("token");

  return (
    <Routes>
      <Route
        path="/"
        element={token ? <Home /> : <Navigate to="/login" state={{ from: location }} />}
      />
      <Route path="/login" element={<Login />} />
      <Route path="/register" element={<Register />} />
      <Route path="/oauth2-success" element={<OAuth2Success />} />
    </Routes>
  );
};

export default App;
