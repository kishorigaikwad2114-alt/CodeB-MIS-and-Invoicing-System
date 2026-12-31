import {useEffect,useState} from 'react'
import api from '../api'
import {Plus,Pencil,Trash2,RotateCcw} from 'lucide-react'

function messageFor(error,fallback){
  return error.response?.data?.message||fallback
}

export default function Brands(){
  const [items,setItems]=useState([])
  const [chains,setChains]=useState([])
  const [groups,setGroups]=useState([])
  const [brandName,setBrandName]=useState('')
  const [chainId,setChainId]=useState('')
  const [editing,setEditing]=useState(null)
  const [filterChain,setFilterChain]=useState('')
  const [filterGroup,setFilterGroup]=useState('')
  const [error,setError]=useState('')
  const [loading,setLoading]=useState(true)

  async function load(){
    try{
      const [brandResponse,chainResponse,groupResponse]=await Promise.all([
        api.get('/brands'),api.get('/chains'),api.get('/groups')
      ])
      setItems(brandResponse.data)
      setChains(chainResponse.data)
      setGroups(groupResponse.data)
      setError('')
    }catch(error){
      setError(messageFor(error,'Unable to load brands, companies, and groups. Check your connection.'))
    }finally{
      setLoading(false)
    }
  }

  useEffect(()=>{load()},[])

  async function save(event){
    event.preventDefault()
    setError('')
    const details={brandName,chainId:Number(chainId)}
    try{
      if(editing){
        await api.put(`/brands/${editing.brandId}`,details)
      }else{
        await api.post('/brands',details)
      }
      resetForm()
      await load()
    }catch(error){
      setError(messageFor(error,'Could not save brand.'))
    }
  }

  function resetForm(){
    setBrandName('')
    setChainId('')
    setEditing(null)
  }

  function startEditing(brand){
    setEditing(brand)
    setBrandName(brand.brandName)
    setChainId(String(brand.chainId))
    setError('')
  }

  async function setActive(brand,active){
    if(!active&&!window.confirm(`Deactivate "${brand.brandName}"?`))return
    setError('')
    try{
      if(active){
        await api.put(`/brands/${brand.brandId}/status`,{active:true})
      }else{
        await api.delete(`/brands/${brand.brandId}`)
      }
      await load()
    }catch(error){
      setError(messageFor(error,'Could not update brand status.'))
    }
  }

  const activeChains=chains.filter(chain=>chain.active)
  const chainNames=new Map(chains.map(chain=>[chain.chainId,chain.companyName]))
  const chainGroups=new Map(chains.map(chain=>[chain.chainId,chain.groupId]))
  const groupNames=new Map(groups.map(group=>[group.groupId,group.groupName]))
  const visibleItems=items.filter(brand=>{
    const matchesChain=!filterChain||String(brand.chainId)===filterChain
    const matchesGroup=!filterGroup||String(chainGroups.get(brand.chainId))===filterGroup
    return matchesChain&&matchesGroup
  })
  const activeCount=items.filter(brand=>brand.active).length

  return <>
    <div className="page-title">
      <div><span className="eyebrow">DIRECTORY</span><h1>Manage Brands</h1><p>Organise brands under their companies and customer groups.</p></div>
    </div>
    {error&&<div className="notice" role="alert">{error}</div>}
    <div className="stat-grid brand-stat-grid">
      <article className="stat-card"><div className="stat-top"><span>Total Groups</span></div><strong>{groups.length}</strong><small>Active and inactive groups</small></article>
      <article className="stat-card"><div className="stat-top"><span>Total Chains</span></div><strong>{chains.length}</strong><small>Companies in the directory</small></article>
      <article className="stat-card"><div className="stat-top"><span>Total Brands</span></div><strong>{items.length}</strong><small>{activeCount} active brands</small></article>
    </div>
    <div className="panel">
      <h2>{editing?'Update Brand':'Add Brand'}</h2>
      <form className="form-grid brand-form" onSubmit={save}>
        <label>Enter Brand Name<input required maxLength="50" placeholder="Enter brand name" value={brandName} onChange={event=>setBrandName(event.target.value)}/></label>
        <label>Select Company<select required value={chainId} onChange={event=>setChainId(event.target.value)}><option value="">Select active company</option>{activeChains.map(chain=><option key={chain.chainId} value={chain.chainId}>{chain.companyName}</option>)}</select></label>
        <div className="brand-form-actions"><button className="primary"><Plus size={16}/>{editing?'Update':'Add Brand'}</button>{editing&&<button type="button" className="secondary" onClick={resetForm}>Cancel</button>}</div>
      </form>
    </div>
    <div className="panel">
      <div className="table-head brand-table-head">
        <h2>Brand directory <span className="count">{visibleItems.length}</span></h2>
        <div className="brand-filters">
          <label>Filter by Company<select aria-label="Filter brands by company" value={filterChain} onChange={event=>setFilterChain(event.target.value)}><option value="">All companies</option>{chains.map(chain=><option key={chain.chainId} value={chain.chainId}>{chain.companyName}</option>)}</select></label>
          <label>Filter by Group<select aria-label="Filter brands by group" value={filterGroup} onChange={event=>setFilterGroup(event.target.value)}><option value="">All groups</option>{groups.map(group=><option key={group.groupId} value={group.groupId}>{group.groupName}</option>)}</select></label>
        </div>
      </div>
      <div className="table-wrap"><table><thead><tr><th>Sr. No.</th><th>Group</th><th>Company</th><th>Brand</th><th>Status</th><th>Actions</th></tr></thead>
        <tbody>
          {visibleItems.map((brand,index)=><tr key={brand.brandId}>
            <td>{index+1}</td>
            <td>{groupNames.get(chainGroups.get(brand.chainId))||'—'}</td>
            <td>{chainNames.get(brand.chainId)||'—'}</td>
            <td><b>{brand.brandName}</b></td>
            <td><span className={brand.active?'status-active':'status-inactive'}>{brand.active?'Active':'Inactive'}</span></td>
            <td className="group-actions">
              <button className="icon-btn" aria-label={`Edit ${brand.brandName}`} title="Edit brand" onClick={()=>startEditing(brand)}><Pencil size={16}/></button>
              {brand.active
                ?<button className="icon-btn danger" aria-label={`Deactivate ${brand.brandName}`} title="Deactivate brand" onClick={()=>setActive(brand,false)}><Trash2 size={16}/></button>
                :<button className="icon-btn restore" aria-label={`Activate ${brand.brandName}`} title="Activate brand" onClick={()=>setActive(brand,true)}><RotateCcw size={16}/></button>}
            </td>
          </tr>)}
          {!loading&&!visibleItems.length&&<tr><td colSpan="6" className="empty">{items.length?'No brands match the selected filters.':'No brands created yet.'}</td></tr>}
          {loading&&<tr><td colSpan="6" className="empty">Loading brands...</td></tr>}
        </tbody>
      </table></div>
    </div>
  </>
}
