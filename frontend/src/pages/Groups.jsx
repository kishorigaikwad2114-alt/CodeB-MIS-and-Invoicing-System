import {useEffect,useState} from 'react'
import api from '../api'
import {Plus,Search,Pencil,Trash2,RotateCcw} from 'lucide-react'

function messageFor(error,fallback){
  return error.response?.data?.message||fallback
}

export default function Groups(){
  const [items,setItems]=useState([])
  const [name,setName]=useState('')
  const [editing,setEditing]=useState(null)
  const [query,setQuery]=useState('')
  const [error,setError]=useState('')
  const [loading,setLoading]=useState(true)

  async function load(){
    try{
      const response=await api.get('/groups')
      setItems(response.data)
      setError('')
    }catch(error){
      setError(messageFor(error,'Unable to load groups. Check your connection.'))
    }finally{
      setLoading(false)
    }
  }

  useEffect(()=>{load()},[])

  async function save(event){
    event.preventDefault()
    setError('')
    try{
      if(editing){
        await api.put(`/groups/${editing.groupId}`,{groupName:name})
      }else{
        await api.post('/groups',{groupName:name})
      }
      setName('')
      setEditing(null)
      await load()
    }catch(error){
      setError(messageFor(error,'Could not save group.'))
    }
  }

  function startEditing(group){
    setEditing(group)
    setName(group.groupName)
    setError('')
  }

  function cancelEditing(){
    setEditing(null)
    setName('')
    setError('')
  }

  async function setActive(group,active){
    if(!active&&!window.confirm(`Deactivate "${group.groupName}"?`))return
    setError('')
    try{
      if(active){
        await api.put(`/groups/${group.groupId}/status`,{active:true})
      }else{
        await api.delete(`/groups/${group.groupId}`)
      }
      await load()
    }catch(error){
      setError(messageFor(error,'Could not update group status.'))
    }
  }

  const filtered=items.filter(group=>(group.groupName||'').toLowerCase().includes(query.toLowerCase()))
  const activeCount=items.filter(group=>group.active).length

  return <>
    <div className="page-title">
      <div><span className="eyebrow">DIRECTORY</span><h1>Manage Groups</h1><p>Create and maintain the groups used to organise chains.</p></div>
    </div>
    {error&&<div className="notice" role="alert">{error}</div>}
    <div className="stat-grid group-stat-grid">
      <article className="stat-card"><div className="stat-top"><span>Active Groups</span></div><strong>{activeCount}</strong><small>{items.length} total groups</small></article>
    </div>
    <div className="panel">
      <h2>{editing?'Edit group name':'Add a group'}</h2>
      <form className="inline-form group-form" onSubmit={save}>
        <label className="group-name-label">{editing?'Edit Group Name:':'Enter Group Name:'}<input required maxLength="255" placeholder="Enter unique group name" value={name} onChange={event=>setName(event.target.value)}/></label>
        <div className="group-form-actions">
          <button className="primary"><Plus size={16}/>{editing?'Update':'Add Group'}</button>
          {editing&&<button type="button" className="secondary" onClick={cancelEditing}>Cancel</button>}
        </div>
      </form>
    </div>
    <div className="panel">
      <div className="table-head">
        <h2>Group directory <span className="count">{items.length}</span></h2>
        <div className="search"><Search size={16}/><input aria-label="Search groups" placeholder="Search groups" value={query} onChange={event=>setQuery(event.target.value)}/></div>
      </div>
      <div className="table-wrap"><table><thead><tr><th>Sr. No.</th><th>Group Name</th><th>Status</th><th>Actions</th></tr></thead>
        <tbody>
          {filtered.map((group,index)=><tr key={group.groupId}>
            <td>{index+1}</td>
            <td><b>{group.groupName}</b></td>
            <td><span className={group.active?'status-active':'status-inactive'}>{group.active?'Active':'Inactive'}</span></td>
            <td className="group-actions">
              <button className="icon-btn" aria-label={`Edit ${group.groupName}`} title="Edit group" onClick={()=>startEditing(group)}><Pencil size={16}/></button>
              {group.active
                ?<button className="icon-btn danger" aria-label={`Deactivate ${group.groupName}`} title="Deactivate group" onClick={()=>setActive(group,false)}><Trash2 size={16}/></button>
                :<button className="icon-btn restore" aria-label={`Activate ${group.groupName}`} title="Activate group" onClick={()=>setActive(group,true)}><RotateCcw size={16}/></button>}
            </td>
          </tr>)}
          {!loading&&!filtered.length&&<tr><td colSpan="4" className="empty">{items.length?'No groups match your search.':'No groups created yet.'}</td></tr>}
          {loading&&<tr><td colSpan="4" className="empty">Loading groups...</td></tr>}
        </tbody>
      </table></div>
    </div>
  </>
}
