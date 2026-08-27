export function Loading({label="Loading your learning journey…"}){return <div className="state-box"><div className="loader"/><p>{label}</p></div>}
export function Empty({title,children,action}){return <div className="state-box empty"><span>↗</span><h2>{title}</h2><p>{children}</p>{action}</div>}
export function ErrorNotice({message}){return message?<div className="error-notice" role="alert">{message}</div>:null}
