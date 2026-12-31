import {useState} from 'react'
import {Routes,Route,Navigate,Link,useNavigate} from 'react-router-dom'
import {LayoutDashboard,Users,FileText,Receipt,LogOut,Menu,Building2,GitBranch,Tags,MapPinned} from 'lucide-react'
import Login from './pages/Login'
import Dashboard from './pages/Dashboard'
import Clients from './pages/Clients'
import Estimates from './pages/Estimates'
import Groups from './pages/Groups'
import Chains from './pages/Chains'
import Brands from './pages/Brands'
import Subzones from './pages/Subzones'
import Invoices from './pages/Invoices'
import CreateInvoice from './pages/CreateInvoice'
function Guard({children}){return localStorage.getItem('ims_token')?children:<Navigate to="/login" replace/>}
function Shell({children}){const [open,setOpen]=useState(false);const nav=useNavigate();const logout=()=>{localStorage.clear();nav('/login')}
return <div className="shell"><aside className={open?'sidebar show':'sidebar'}><div className="brand"><span className="brand-mark">B</span><div><b>Code-B</b><small>Management System</small></div></div><nav><Link to="/"><LayoutDashboard/>Dashboard</Link><Link to="/groups"><Building2/>Manage Groups</Link><Link to="/chains"><GitBranch/>Manage Chain</Link><Link to="/brands"><Tags/>Manage Brands</Link><Link to="/subzones"><MapPinned/>Manage SubZones</Link><Link to="/clients"><Users/>Clients</Link><Link to="/estimates"><FileText/>Estimates</Link><Link to="/invoices"><Receipt/>Invoices</Link></nav><button className="logout" onClick={logout}><LogOut/>Sign out</button></aside><main className="main"><header><button className="mobile-menu" onClick={()=>setOpen(!open)}><Menu/></button><div><span className="eyebrow">CODE-B / WORKSPACE</span><h2>Sales Operations</h2></div><span className="avatar">{(localStorage.getItem('ims_name')||'U').charAt(0).toUpperCase()}</span></header><section className="content">{children}</section></main></div>}
export default function App(){return <Routes><Route path="/login" element={<Login/>}/><Route path="/" element={<Guard><Shell><Dashboard/></Shell></Guard>}/><Route path="/groups" element={<Guard><Shell><Groups/></Shell></Guard>}/><Route path="/chains" element={<Guard><Shell><Chains/></Shell></Guard>}/><Route path="/brands" element={<Guard><Shell><Brands/></Shell></Guard>}/><Route path="/subzones" element={<Guard><Shell><Subzones/></Shell></Guard>}/><Route path="/clients" element={<Guard><Shell><Clients/></Shell></Guard>}/><Route path="/estimates" element={<Guard><Shell><Estimates/></Shell></Guard>}/><Route path="/invoices/create/:estimateId" element={<Guard><Shell><CreateInvoice/></Shell></Guard>}/><Route path="/invoices" element={<Guard><Shell><Invoices/></Shell></Guard>}/><Route path="*" element={<Navigate to="/" replace/>}/></Routes>}
