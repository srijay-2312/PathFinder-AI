import { NavLink, Outlet } from "react-router-dom";
import { useAuth } from "../context/AuthContext";

const links = [["/dashboard","⌂","Dashboard"],["/path","↗","My Path"],["/current-skill","◎","Current Skill"],["/projects","◇","Projects"],["/assessments","▣","Assessments"],["/progress","▥","Progress"],["/assistant","✦","AI Assistant"],["/history","◷","History"],["/profile","○","Profile"],["/settings","⚙","Settings"]];
export default function AppShell(){
  const { user, logout }=useAuth();
  return <div className="app-layout"><aside className="app-sidebar"><NavLink className="brand" to="/"><span>P</span>PathFinder <b>AI</b></NavLink><nav>{links.map(([to,icon,label])=><NavLink key={to} to={to}><i>{icon}</i>{label}</NavLink>)}</nav><div className="user-mini"><span>{user?.fullName?.slice(0,2).toUpperCase()}</span><div><b>{user?.fullName}</b><small>{user?.email}</small></div><button onClick={logout} title="Sign out">↪</button></div></aside><main className="app-content"><Outlet/></main></div>;
}
