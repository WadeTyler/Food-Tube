"use client";
import {NavbarSpacer} from "@/components/Navbar";
import {FormError1, TextInputContainer1} from "@/components/input";
import React, {useState} from "react";
import {Button1} from "@/components/button";
import Link from "next/dist/client/link";
import {useMutation, useQueryClient} from "@tanstack/react-query";
import {registerV1} from "@/lib/auth/auth.api";
import {getErrorMessage} from "@/lib/errors/errors.util";
import {useRouter} from "next/dist/client/components/navigation";

export default function RegisterPage() {
  const router = useRouter();
  const queryClient = useQueryClient();

  const [email, setEmail] = useState("");
  const [username, setUsername] = useState("");
  const [password, setPassword] = useState("");

  const {mutate, isPending: isRegistering, error: registerError} = useMutation({
    mutationFn: registerV1,
    onSuccess: async () => {
      await queryClient.invalidateQueries({queryKey: ["authUser"]});
      router.push("/");
    }
  });

  const handleSubmit = (e: React.FormEvent) => {
    e.preventDefault();
    if (!email || !username || !password) return;
    mutate({email, username, password});
  }

  return (
    <>
      <NavbarSpacer/>
      <div className="w-full flex items-center justify-center page-padding">

        <form className="form-1 max-w-2xl!" onSubmit={handleSubmit}>
          <h1 className="form-title">
            Register
          </h1>
          <p className="form-subtitle">Let&#39;s make your account!</p>

          <hr className="mb-4"/>

          <TextInputContainer1 label="Email" id="email" name="email" value={email} setValue={setEmail}
                               placeholder="Enter email" type="email"
          />

          <TextInputContainer1 label="Username" id="username" name="username" value={username} setValue={setUsername}
                               placeholder="Enter username"
          />

          <TextInputContainer1 label="Password" id="password" name="password" type="password" value={password}
                               setValue={setPassword}
                               placeholder="Enter password"
          />

          <FormError1 message={getErrorMessage(registerError)} />

          <Button1 type="submit" className="mb-2 w-full" disabled={isRegistering || !username || !password}
                   loading={isRegistering}>
            Register
          </Button1>

          <Link href="/login" className="text-accent text-center w-full block">
            Already have an account? Login here!
          </Link>
        </form>

      </div>
    </>
  );
}