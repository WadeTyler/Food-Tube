"use client";
import {NavbarSpacer} from "@/components/Navbar";
import {FormError1, TextInputContainer1} from "@/components/input";
import React, {useState} from "react";
import {Button1} from "@/components/button";
import Link from "next/dist/client/link";
import {useMutation, useQueryClient} from "@tanstack/react-query";
import {loginV1} from "@/lib/auth/auth.api";
import {getErrorMessage} from "@/lib/errors/errors.util";
import {useRouter} from "next/dist/client/components/navigation";

export default function LoginPage() {
  const router = useRouter();
  const queryClient = useQueryClient();

  const [username, setUsername] = useState("");
  const [password, setPassword] = useState("");

  const {mutate, isPending: isLoggingIn, error: loginError} = useMutation({
    mutationFn: loginV1,
    onSuccess: () => {
      queryClient.invalidateQueries({queryKey: ["authUser"]});
      router.push("/");
    }
  });


  const handleSubmit = (e: React.FormEvent) => {
    e.preventDefault();
    if (!username || !password) return;
    mutate({username, password});
  }

  return (
    <>
      <NavbarSpacer/>
      <div className="w-full flex items-center justify-center page-padding">

        <form className="form-1 max-w-2xl!" onSubmit={handleSubmit}>
          <h1 className="form-title">
            Login
          </h1>
          <p className="form-subtitle">Welcome back!</p>

          <hr className="mb-4"/>

          <TextInputContainer1 label="Username" id="username" name="username" value={username} setValue={setUsername}
                               placeholder="Enter username or email"
          />

          <TextInputContainer1 label="Password" id="password" name="password" type="password" value={password}
                               setValue={setPassword}
                               placeholder="Enter password"
          />

          <FormError1 message={getErrorMessage(loginError)} />

          <Button1 type="submit" className="mb-2 w-full" disabled={isLoggingIn || !username || !password}
                   loading={isLoggingIn}>
            Login
          </Button1>

          <Link href="/register" className="text-accent text-center w-full block">
            Don&#39;t have an account? Register here!
          </Link>
        </form>

      </div>
    </>
  );
}