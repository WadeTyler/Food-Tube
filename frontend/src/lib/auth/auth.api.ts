import axiosInstance from "@/lib/axios/axiosInstance";
import {AppUser, LoginRequest, RegisterRequest} from "@/lib/auth/auth";
import {AxiosResponse} from "axios";

// V1 Endpoints

export async function getAuthUserV1(): Promise<AppUser> {
  return await axiosInstance.get("/api/v1/auth")
    .then((res: AxiosResponse<AppUser>) => res.data);
}

export async function registerV1(registerRequest: RegisterRequest): Promise<void> {
  await axiosInstance.post("/api/v1/auth/register", registerRequest);
}

export async function loginV1(loginRequest: LoginRequest): Promise<void> {
  await axiosInstance.post("/api/v1/auth/login", loginRequest);
}

export async function logoutV1(): Promise<void> {
  await axiosInstance.post("/api/v1/auth/logout");
}