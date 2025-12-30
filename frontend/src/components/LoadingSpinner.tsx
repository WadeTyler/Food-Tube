import {faSpinner} from "@fortawesome/free-solid-svg-icons";
import {FontAwesomeIcon} from "@fortawesome/react-fontawesome";

type LoadingSpinnerProps = {
  className?: string;
}

export default function LoadingSpinner({className}: LoadingSpinnerProps) {
  return <FontAwesomeIcon icon={faSpinner} className={`animate-spin ${className}`} />
}