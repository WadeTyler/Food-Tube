"use client";
import Logo from "@/components/Logo";
import SearchBar from "@/components/SearchBar";
import {Button1} from "@/components/button";
import {useMutation, useQuery, useQueryClient} from "@tanstack/react-query";
import {getAuthUserV1, logoutV1} from "@/lib/auth/auth.api";
import {FontAwesomeIcon,} from "@fortawesome/react-fontawesome";
import {faUser} from "@fortawesome/free-solid-svg-icons";
import {useRef, useState} from "react";
import Link from "next/dist/client/link";
import {AppUser} from "@/lib/auth/auth";
import LoadingSpinner from "@/components/LoadingSpinner";
import {useClickAway} from "@/hooks/useClickAway";

export default function Navbar() {

  const {data: authUser, isLoading: loadingAuthUser} = useQuery({queryKey: ["authUser"], queryFn: getAuthUserV1});

  return (
    <header
      className="fixed top-0 left-0 w-full z-1000 bg-background-secondary shadow-lg px-4 py-2 max-h-16 h-full flex items-center justify-center">
      <nav className="container mx-auto flex items-center justify-between">
        <Logo/>

        <SearchBar/>

        <ul className="list-none flex items-center gap-2">
          {loadingAuthUser && <LoadingSpinner/>}
          {!loadingAuthUser && !authUser && (
            <>
              <Button1 type="link" href="/login">
                Login
              </Button1>
              <Button1 type="link" href="/register">
                Register
              </Button1>
            </>
          )}
          {!loadingAuthUser && authUser && <ProfileDropdown authUser={authUser}/>}
        </ul>

      </nav>
    </header>
  )
}

export function NavbarSpacer() {
  return <div className="h-16"/>
}

export function ProfileDropdown({authUser}: {
  authUser: AppUser;
}) {

  const queryClient = useQueryClient();

  const [open, setOpen] = useState(false);

  const dropdownRef = useRef<HTMLDivElement>(null);
  useClickAway(dropdownRef, () => setOpen(false));

  const {mutate: logout, isPending: isLoggingOut} = useMutation({
    mutationFn: logoutV1,
    onSuccess: async () => {
      queryClient.setQueryData(["authUser"], null);
      await queryClient.invalidateQueries({queryKey: ["authUser"]});
    }
  });

  return (
    <div className="relative" ref={dropdownRef}>
      <div
        className="w-8 h-8 bg-accent hover:bg-accent/80 cursor-pointer duration-300 text-accent-foreground
        rounded-full flex items-center justify-center"
        onClick={() => setOpen(prev => !prev)}
      >
        <FontAwesomeIcon icon={faUser}/>
      </div>
      {open && (
        <ul className="absolute right-0 top-full w-48 bg-background-secondary shadow-xl list-none flex flex-col gap-2
          text-accent text-base p-2 rounded-md">
          <span className="text-foreground px-2 py-1 border-b-secondary border-b text-sm">{authUser.username}</span>
          <Link href={`/user/${authUser.id}`}>
            <li className="hover:bg-accent rounded-md hover:text-accent-foreground px-2 py-1 duration-300"> Profile</li>
          </Link>
          <Link href="/settings">
            <li className="hover:bg-accent rounded-md hover:text-accent-foreground px-2 py-1 duration-300">Settings</li>
          </Link>
          <li className="hover:bg-accent rounded-md hover:text-accent-foreground px-2 py-1 duration-300"
              onClick={() => logout()}
          >
            {isLoggingOut ? <LoadingSpinner/> : "Logout"}
          </li>
        </ul>
      )}

    </div>
  )
}