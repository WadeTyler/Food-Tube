"use client";

import {FormEvent, useState} from "react";

export default function SearchBar() {
  const [searchInput, setSearchInput] = useState("");

  function handleSearch(e: FormEvent) {
    e.preventDefault();
    console.log("Searching...", searchInput);
  }

  return (
    <form onSubmit={handleSearch} className="max-w-3xl w-full">
      <input type="text" className="input-1" placeholder="Search..."
             value={searchInput} onChange={e => setSearchInput(e.target.value)}
      />
    </form>
  )
}