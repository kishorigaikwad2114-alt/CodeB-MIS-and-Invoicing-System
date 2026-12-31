import {useEffect,useState} from 'react'
import api from '../api'
import {Plus,Pencil,Trash2,RotateCcw} from 'lucide-react'

function messageFor(error,fallback){
  return error.response?.data?.message||fallback
}

export default function Subzones(){
  const [items,setItems]=useState([])
  const [brands,setBrands]=useState([])
  const [chains,setChains]=useState([])
  const [groups,setGroups]=useState([])
  const [subzoneName,setSubzoneName]=useState('')
  const [brandId,setBrandId]=useState('')
  const [editing,setEditing]=useState(null)
  const [filterBrand,setFilterBrand]=useState('')
  const [filterChain,setFilterChain]=useState('')
  const [filterGroup,setFilterGroup]=useState('')
  const [error,setError]=useState('')
  const [loading,setLoading]=useState(true)

  async function load(){
    try{
      const [zoneResponse,brandResponse,chainResponse,groupResponse]=await Promise.all([
        api.get('/subzones'),api.get('/brands'),api.get('/chains'),api.get('/groups')
      ])
      setItems(zoneResponse.data)
      setBrands(brandResponse.data)
      setChains(chainResponse.data)
      setGroups(groupResponse.data)
      setError('')
    }catch(error){
      setError(messageFor(error,'Unable to load zones and related records. Check your connection.'))
    }finally{
      setLoading(false)
    }
  }

  useEffect(()=>{load()},[])

  async function save(event){
    event.preventDefault()
    setError('')
    const details={subzoneName,brandId:Number(brandId)}
    try{
      if(editing){
        await api.put(`/subzones/${editing.subzoneId}`,details)
      }else{
        await api.post('/subzones',details)
      }
      resetForm()
      await load()
    }catch(error){
      setError(messageFor(error,'Could not save zone.'))
    }
  }

  function resetForm(){
    setSubzoneName('')
    setBrandId('')
    setEditing(null)
  }

  function startEditing(zone){
    setEditing(zone)
    setSubzoneName(zone.subzoneName)
    setBrandId(String(zone.brandId))
    setError('')
  }

  async function setActive(zone,active){
    if(!active&&!window.confirm(`Deactivate "${zone.subzoneName}"?`))return
    setError('')
    try{
      if(active){
        await api.put(`/subzones/${zone.subzoneId}/status`,{active:true})
      }else{
        await api.delete(`/subzones/${zone.subzoneId}`)
      }
      await load()
    }catch(error){
      setError(messageFor(error,'Could not update zone status.'))
    }
  }

  const activeBrands=brands.filter(brand=>brand.active)
  const brandNames=new Map(brands.map(brand=>[brand.brandId,brand.brandName]))
  const brandChains=new Map(brands.map(brand=>[brand.brandId,brand.chainId]))
  const chainNames=new Map(chains.map(chain=>[chain.chainId,chain.companyName]))
  const chainGroups=new Map(chains.map(chain=>[chain.chainId,chain.groupId]))
  const groupNames=new Map(groups.map(group=>[group.groupId,group.groupName]))
  const visibleItems=items.filter(zone=>{
    const parentChainId=brandChains.get(zone.brandId)
    const matchesBrand=!filterBrand||String(zone.brandId)===filterBrand
    const matchesChain=!filterChain||String(parentChainId)===filterChain
    const matchesGroup=!filterGroup||String(chainGroups.get(parentChainId))===filterGroup
    return matchesBrand&&matchesChain&&matchesGroup
  })
  const activeCount=items.filter(zone=>zone.active).length

  return <>
    <div className="page-title">
      <div><span className="eyebrow">DIRECTORY</span><h1>Manage SubZones</h1><p>Organise locations under brands, companies, and customer groups.</p></div>
    </div>
    {error&&<div className="notice" role="alert">{error}</div>}
    <div className="stat-grid zone-stat-grid">
      <article className="stat-card"><div className="stat-top"><span>Total Groups</span></div><strong>{groups.length}</strong><small>Groups in the directory</small></article>
      <article className="stat-card"><div className="stat-top"><span>Total Chains</span></div><strong>{chains.length}</strong><small>Companies in the directory</small></article>
      <article className="stat-card"><div className="stat-top"><span>Total Brands</span></div><strong>{brands.length}</strong><small>Brands in the directory</small></article>
      <article className="stat-card"><div className="stat-top"><span>Total Zones</span></div><strong>{items.length}</strong><small>{activeCount} active zones</small></article>
    </div>
    <div className="panel">
      <h2>{editing?'Update Zone':'Add Zone'}</h2>
      <form className="form-grid zone-form" onSubmit={save}>
        <label>Enter Zone Name<input required maxLength="50" placeholder="Enter zone name" value={subzoneName} onChange={event=>setSubzoneName(event.target.value)}/></label>
        <label>Select Brand<select required value={brandId} onChange={event=>setBrandId(event.target.value)}><option value="">Select active brand</option>{activeBrands.map(brand=><option key={brand.brandId} value={brand.brandId}>{brand.brandName}</option>)}</select></label>
        <div className="zone-form-actions"><button className="primary"><Plus size={16}/>{editing?'Update Zone':'Add Zone'}</button>{editing&&<button type="button" className="secondary" onClick={resetForm}>Cancel</button>}</div>
      </form>
    </div>
    <div className="panel">
      <div className="table-head zone-table-head">
        <h2>Zone directory <span className="count">{visibleItems.length}</span></h2>
        <div className="zone-filters">
          <label>Filter by Brand<select aria-label="Filter zones by brand" value={filterBrand} onChange={event=>setFilterBrand(event.target.value)}><option value="">All brands</option>{brands.map(brand=><option key={brand.brandId} value={brand.brandId}>{brand.brandName}</option>)}</select></label>
          <label>Filter by Company<select aria-label="Filter zones by company" value={filterChain} onChange={event=>setFilterChain(event.target.value)}><option value="">All companies</option>{chains.map(chain=><option key={chain.chainId} value={chain.chainId}>{chain.companyName}</option>)}</select></label>
          <label>Filter by Group<select aria-label="Filter zones by group" value={filterGroup} onChange={event=>setFilterGroup(event.target.value)}><option value="">All groups</option>{groups.map(group=><option key={group.groupId} value={group.groupId}>{group.groupName}</option>)}</select></label>
        </div>
      </div>
      <div className="table-wrap"><table><thead><tr><th>Sr. No.</th><th>Zone</th><th>Brand</th><th>Company</th><th>Group</th><th>Status</th><th>Actions</th></tr></thead>
        <tbody>
          {visibleItems.map((zone,index)=>{
            const parentChainId=brandChains.get(zone.brandId)
            return <tr key={zone.subzoneId}>
              <td>{index+1}</td>
              <td><b>{zone.subzoneName}</b></td>
              <td>{brandNames.get(zone.brandId)||'—'}</td>
              <td>{chainNames.get(parentChainId)||'—'}</td>
              <td>{groupNames.get(chainGroups.get(parentChainId))||'—'}</td>
              <td><span className={zone.active?'status-active':'status-inactive'}>{zone.active?'Active':'Inactive'}</span></td>
              <td className="group-actions">
                <button className="icon-btn" aria-label={`Edit ${zone.subzoneName}`} title="Edit zone" onClick={()=>startEditing(zone)}><Pencil size={16}/></button>
                {zone.active
                  ?<button className="icon-btn danger" aria-label={`Deactivate ${zone.subzoneName}`} title="Deactivate zone" onClick={()=>setActive(zone,false)}><Trash2 size={16}/></button>
                  :<button className="icon-btn restore" aria-label={`Activate ${zone.subzoneName}`} title="Activate zone" onClick={()=>setActive(zone,true)}><RotateCcw size={16}/></button>}
              </td>
            </tr>
          })}
          {!loading&&!visibleItems.length&&<tr><td colSpan="7" className="empty">{items.length?'No zones match the selected filters.':'No zones created yet.'}</td></tr>}
          {loading&&<tr><td colSpan="7" className="empty">Loading zones...</td></tr>}
        </tbody>
      </table></div>
    </div>
  </>
}
