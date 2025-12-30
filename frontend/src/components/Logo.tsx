import {FontAwesomeIcon} from "@fortawesome/react-fontawesome";
import {faVideo} from "@fortawesome/free-solid-svg-icons";
import Link from "next/dist/client/link";

export default function Logo() {
  return (
    <Link href="/">
      <span className="inline-flex items-center text-accent font-bold">
     <FontAwesomeIcon icon={faVideo} className="mr-2 h-8 w-8" />
        FoodTube
      </span>
    </Link>
  )
}