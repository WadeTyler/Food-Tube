import Link from "next/dist/client/link";
import LoadingSpinner from "@/components/LoadingSpinner";

interface ButtonProps {
  children: React.ReactNode;
  className?: string;
  disabled?: boolean;
  loading?: boolean;
  onClick?: () => void;
  type?: "button" | "submit" | "reset" | "link";
  href?: string;
}

export function Button1({type = "button", ...props}: ButtonProps) {
  if (type === "link") {
    if (props.href) {
      return <Link href={props.href} className={`button-1 ${props.className}`}>
        {props.loading
          ? <LoadingSpinner/>
          : props.children
        }
      </Link>
    } else {
      throw new Error("Link button must have href prop");
    }
  } else {
    return (
      <button className={`button-1 ${props.className}`}
              disabled={props.disabled}
              onClick={props.onClick}
              type={type}
      >
        {props.loading
          ? <LoadingSpinner/>
          : props.children
        }
      </button>
    );
  }

}