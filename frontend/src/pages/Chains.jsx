import {useEffect,useState} from 'react'
import api from '../api'
import {Plus,Pencil,Trash2,RotateCcw} from 'lucide-react'

function messageFor(error,fallback){
  return error.response?.data?.message||fallback
}

export default function Chains(){
  const [items,setItems]=useState([])
  const [groups,setGroups]=useState([])
  const [companyName,setCompanyName]=useState('')
  const [gstnNo,setGstnNo]=useState('')
  const [groupId,setGroupId]=useState('')
  const [editing,setEditing]=useState(null)
  const [filterGroup,setFilterGroup]=useState('')
  const [error,setError]=useState('')
  const [loading,setLoading]=useState(true)

  async function load(){
    try{
      const [chainResponse,groupResponse]=await Promise.all([api.get('/chains'),api.get('/groups')])
      setItems(chainResponse.data)
      setGroups(groupResponse.data)
      setError('')
    }catch(error){
      setError(messageFor(error,'Unable to load chains and groups. Check your connection.'))
    }finally{
      setLoading(false)
    }
  }

  useEffect(()=>{load()},[])

  async function save(event){
    event.preventDefault()
    setError('')
    const details={companyName,gstnNo:gstnNo.trim().toUpperCase(),groupId:Number(groupId)}
    try{
      if(editing){
        await api.put(`/chains/${editing.chainId}`,details)
      }else{
        await api.post('/chains',details)
      }
      resetForm()
      await load()
    }catch(error){
      setError(messageFor(error,'Could not save company.'))
    }
  }

  function resetForm(){
    setCompanyName('')
    setGstnNo('')
    setGroupId('')
    setEditing(null)
  }

  function startEditing(chain){
    setEditing(chain)
    setCompanyName(chain.companyName)
    setGstnNo(chain.gstnNo)
    setGroupId(String(chain.groupId))
    setError('')
  }

  async function setActive(chain,active){
    if(!active&&!window.confirm(`Deactivate "${chain.companyName}"?`))return
    setError('')
    try{
      if(active){
        await api.put(`/chains/${chain.chainId}/status`,{active:true})
      }else{
        await api.delete(`/chains/${chain.chainId}`)
      }
      await load()
    }catch(error){
      setError(messageFor(error,'Could not update company status.'))
    }
  }

  const activeGroups=groups.filter(group=>group.active)
  const visibleItems=items.filter(chain=>!filterGroup||String(chain.groupId)===filterGroup)
  const groupNames=new Map(groups.map(group=>[group.groupId,group.groupName]))
  const activeCount=items.filter(chain=>chain.active).length

  return <>
    <div className="page-title">
      <div><span className="eyebrow">DIRECTORY</span><h1>Manage Chain</h1><p>Manage companies and their GST registrations by customer group.</p></div>
    </div>
    {error&&<div className="notice" role="alert">{error}</div>}
    <div className="stat-grid chain-stat-grid">
      <article className="stat-card"><div className="stat-top"><span>Total Groups</span></div><strong>{groups.length}</strong><small>Active and inactive groups</small></article>
      <article className="stat-card"><div className="stat-top"><span>Total Chains</span></div><strong>{items.length}</strong><small>{activeCount} active companies</small></article>
    </div>
    <div className="panel">
      <h2>{editing?'Update company':'Add Company'}</h2>
      <form className="form-grid chain-form" onSubmit={save}>
        <label>Enter Company Name<input required maxLength="255" placeholder="Enter company name" value={companyName} onChange={event=>setCompanyName(event.target.value)}/></label>
        <label>Enter GSTN<input required minLength="15" maxLength="15" pattern="[0-9]{2}[A-Za-z]{5}[0-9]{4}[A-Za-z][A-Za-z0-9]Z[A-Za-z0-9]" title="Enter a valid 15-character GSTIN" placeholder="15-character GSTIN" value={gstnNo} onChange={event=>setGstnNo(event.target.value.toUpperCase())}/></label>
        <label>Select Group<select required value={groupId} onChange={event=>setGroupId(event.target.value)}><option value="">Select active group</option>{activeGroups.map(group=><option key={group.groupId} value={group.groupId}>{group.groupName}</option>)}</select></label>
        <div className="chain-form-actions"><button className="primary"><Plus size={16}/>{editing?'Update':'Add Company'}</button>{editing&&<button type="button" className="secondary" onClick={resetForm}>Cancel</button>}</div>
      </form>
    </div>
    <div className="panel">
      <div className="table-head chain-table-head">
        <h2>Company directory <span className="count">{visibleItems.length}</span></h2>
        <label className="group-filter">Filter by Group<select aria-label="Filter chains by group" value={filterGroup} onChange={event=>setFilterGroup(event.target.value)}><option value="">All groups</option>{activeGroups.map(group=><option key={group.groupId} value={group.groupId}>{group.groupName}</option>)}</select></label>
      </div>
      <div className="table-wrap"><table><thead><tr><th>Sr. No.</th><th>Group Name</th><th>Company</th><th>GSTN</th><th>Status</th><th>Actions</th></tr></thead>
        <tbody>
          {visibleItems.map((chain,index)=><tr key={chain.chainId}>
            <td>{index+1}</td>
            <td>{groupNames.get(chain.groupId)||'—'}</td>
            <td><b>{chain.companyName}</b><small>Chain #{chain.chainId}</small></td>
            <td>{chain.gstnNo}</td>
            <td><span className={chain.active?'status-active':'status-inactive'}>{chain.active?'Active':'Inactive'}</span></td>
            <td className="group-actions">
              <button className="icon-btn" aria-label={`Edit ${chain.companyName}`} title="Edit company" onClick={()=>startEditing(chain)}><Pencil size={16}/></button>
              {chain.active
                ?<button className="icon-btn danger" aria-label={`Deactivate ${chain.companyName}`} title="Deactivate company" onClick={()=>setActive(chain,false)}><Trash2 size={16}/></button>
                :<button className="icon-btn restore" aria-label={`Activate ${chain.companyName}`} title="Activate company" onClick={()=>setActive(chain,true)}><RotateCcw size={16}/></button>}
            </td>
          </tr>)}
          {!loading&&!visibleItems.length&&<tr><td colSpan="6" className="empty">{items.length?'No companies in this group.':'No companies created yet.'}</td></tr>}
          {loading&&<tr><td colSpan="6" className="empty">Loading companies...</td></tr>}
        </tbody>
      </table></div>
    </div>
  </>
}
