import { useState } from "react";
import AuthLayout from "../layouts/AuthLayout";
import { LogIn } from "lucide-react";
import { Link, useNavigate } from "react-router-dom";
import { useMutation } from "@tanstack/react-query";
import { loginUser, resendVerificationCode } from "@/api/user";
import type { AxiosError } from "axios";
import { toast, ToastContainer } from "react-toastify";

const Login = () => {
  const [data, setData] = useState({
    email: "",
    password: "",
  });
  const navigate = useNavigate();

  const { mutate: resend } = useMutation({
    mutationKey: ["resend-code"],
    mutationFn: (userId: number) => resendVerificationCode(userId),
  });

  const { mutate: login } = useMutation({
    mutationKey: ["login-user"],
    mutationFn: () => loginUser(data),
    onSuccess: () => {
      console.log(data);
    },
    onError: (err: AxiosError) => {
      let userId = Number((err.response?.data as string).split(" ")[0]);
      if (!Number.isNaN(userId)) {
        resend(userId);
        navigate("/auth/verify/", {
          state: { fromSignup: true, userId },
        });
      } else toast(err.response?.data as string);
      console.log(err);
    },
  });

  return (
    <AuthLayout>
      <div className="flex items-center justify-center h-screen flex-col">
        <div className="p-10 rounded-lg bg-white shadow z-20">
          <form
            className="w-[400px]"
            onSubmit={(e) => {
              e.preventDefault();
              login();
            }}
          >
            <h1 className="text-center mb-7 flex items-center justify-center gap-3 font-semibold text-lg">
              <LogIn />
              <span>Log In</span>
            </h1>
            <div className="flex flex-col gap-2 mb-4">
              <label htmlFor="email" className="font-semibold">
                Email
              </label>
              <input
                type="email"
                placeholder="Enter Email"
                id="email"
                className="px-4 py-2 rounded-md border border-gray-200 outline-none focus:shadow-md"
                value={data.email}
                onChange={(e) => setData({ ...data, email: e.target.value })}
              />
            </div>
            <div className="flex flex-col gap-2 mb-4">
              <label htmlFor="password" className="font-semibold">
                Password
              </label>
              <input
                type="password"
                placeholder="Enter Password"
                id="password"
                className="px-4 py-2 rounded-md border border-gray-200 outline-none focus:shadow-md"
                value={data.password}
                onChange={(e) => setData({ ...data, password: e.target.value })}
              />
            </div>
            <button className="px-4 py-3 rounded-lg shadow bg-gray-200 w-full  mt-5 cursor-pointer hover:bg-gray-100 font-semibold upper">
              Submit
            </button>
          </form>
          <div className="relative mt-7">
            <div className="h-px w-full bg-gray-600"></div>
            <span className="absolute top-1/2 left-1/2 -translate-1/2 bg-white px-5">
              or
            </span>
          </div>
          <button className="flex items-center justify-center gap-5 mt-5 w-full px-5 py-3 border border-gray-200 rounded-lg cursor-pointer hover:shadow-md">
            <img src="/imgs/google.png" className="w-6" />
            <span className="font-semibold">Continue with Google</span>
          </button>
        </div>
        <div className="bg-gray-200 rounded-lg py-5 w-[480px] -mt-5 z-10 pt-10 shadow">
          <h1 className="text-center">
            Don't have an account yet ?{" "}
            <Link className="font-bold" to={"/auth/signup"}>
              Sign Up
            </Link>
          </h1>
        </div>
      </div>
      <ToastContainer />
    </AuthLayout>
  );
};

export default Login;
