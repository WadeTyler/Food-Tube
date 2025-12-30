interface TextInputContainerProps {
  label: string;
  id: string;
  name: string;
  placeholder?: string;
  type?: "text" | "email" | "password";
  value: string;
  setValue: (value: string) => void;
  disabled?: boolean;
}

export function TextInputContainer1(props: TextInputContainerProps) {
  return (
    <div className="input-container">
      <label htmlFor={props.id} className="input-label-1">
        {props.label}
      </label>

      <input type={props.type} id={props.id} className="input-1" placeholder={props.placeholder} value={props.value}
             onChange={e => props.setValue(e.target.value)} disabled={props.disabled}/>
    </div>
  )
}

export function FormError1({message}: {message?: string}) {
  if (message) {
    return <p className="form-error-1 mb-2">{message}</p>
  }
  return null;
}