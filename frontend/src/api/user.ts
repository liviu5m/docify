import axios, { AxiosError } from "axios";

const baseUrl = import.meta.env.VITE_API_URL;

type SignUpData = {
  email: string;
  name: string;
  password: string;
  passwordConfirmation: string;
};

type LoginData = {
  email: string;
  password: string;
};

export async function signUp(data: SignUpData) {
  const response = await axios.post(`${baseUrl}/auth/signup`, data);
  return response.data;
}

export async function checkVerificationCode(code: string, userId: number) {
  const response = await axios.post(`${baseUrl}/auth/verify`, {
    code,
    userId,
  });
  return response.data;
}

export async function resendVerificationCode(userId: number) {
  const response = await axios.post(`${baseUrl}/auth/resend`, {
    userId,
  });
  return response.data;
}

export async function loginUser(data: LoginData) {
  const response = await axios.post(`${baseUrl}/auth/login`, data, {
    withCredentials: true,
  });
  return response.data;
}
export async function getUser() {
  const response = await axios.get(`${baseUrl}/auth/jwt`, {
    withCredentials: true,
  });
  return response.data;
}
