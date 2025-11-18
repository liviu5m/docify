import { QueryClient, QueryClientProvider } from "@tanstack/react-query";
import "./App.css";
import { AppProvider } from "./lib/AppContext";
import { BrowserRouter, Route, Routes } from "react-router-dom";
import AuthRequiredRoute from "./components/middlewares/AuthRequiredRoute";
import NonAuthRequiredRoute from "./components/middlewares/NonAuthRequiredRoute";
import Signup from "./components/pages/Signup";
import Home from "./components/pages/Home";
import Login from "./components/pages/Login";
import Verify from "./components/pages/Verify";

function App() {
  const queryClient = new QueryClient();
  return (
    <QueryClientProvider client={queryClient}>
      <AppProvider>
        <BrowserRouter>
          <Routes>
            <Route
              path="/*"
              element={
                <AuthRequiredRoute>
                  <Routes>
                    <Route path="/" element={<Home />} />
                  </Routes>
                </AuthRequiredRoute>
              }
            />
            <Route
              path="/auth/*"
              element={
                <NonAuthRequiredRoute>
                  <Routes>
                    <Route path="/login" element={<Login />} />
                    <Route path="/signup" element={<Signup />} />
                    <Route path="/verify" element={<Verify />} />
                  </Routes>
                </NonAuthRequiredRoute>
              }
            />
          </Routes>
        </BrowserRouter>
      </AppProvider>
    </QueryClientProvider>
  );
}

export default App;
