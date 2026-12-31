import {useEffect,useState} from 'react'
import {useNavigate} from 'react-router-dom'
import api from '../api'
import {Plus,Pencil,Trash2,RotateCcw,CreditCard,FilePlus2} from 'lucide-react'

function messageFor(error,fallback){
  return error.response?.data?.message||fallback
}

function money(value){
  return Number(value||0).toLocaleString('en-IN',{minimumFractionDigits:2,maximumFractionDigits:2})
}

export default function Estimates(){
  const navigate=useNavigate()
  const [items,setItems]=useState([])
  const [groups,setGroups]=useState([])
  const [chains,setChains]=useState([])
  const [brands,setBrands]=useState([])
  const [zones,setZones]=useState([])
  const [service,setService]=useState('')
  const [groupId,setGroupId]=useState('')
  const [chainId,setChainId]=useState('')
  const [brandId,setBrandId]=useState('')
  const [subzoneId,setSubzoneId]=useState('')
  const [qty,setQty]=useState('')
  const [costPerUnit,setCostPerUnit]=useState('')
  const [deliveryDate,setDeliveryDate]=useState('')
  const [deliveryDetails,setDeliveryDetails]=useState('')
  const [editing,setEditing]=useState(null)
  const [filterGroup,setFilterGroup]=useState('')
  const [filterChain,setFilterChain]=useState('')
  const [filterBrand,setFilterBrand]=useState('')
  const [paymentsByEstimate,setPaymentsByEstimate]=useState({})
  const [invoiceByEstimate,setInvoiceByEstimate]=useState({})
  const [paymentEstimate,setPaymentEstimate]=useState(null)
  const [paymentAmount,setPaymentAmount]=useState('')
  const [paymentDate,setPaymentDate]=useState(new Date().toISOString().slice(0,10))
  const [paymentMethod,setPaymentMethod]=useState('')
  const [paymentReference,setPaymentReference]=useState('')
  const [error,setError]=useState('')
  const [loading,setLoading]=useState(true)

  async function load(){
    try{
      const [estimateResponse,groupResponse,chainResponse,brandResponse,zoneResponse,clientResponse,paymentResponse,invoiceResponse]=await Promise.all([
        api.get('/estimates'),api.get('/groups'),api.get('/chains'),api.get('/brands'),api.get('/subzones'),api.get('/clients'),api.get('/payments'),api.get('/invoices')
      ])
      const nextGroups=groupResponse.data
      const nextChains=chainResponse.data
      const nextBrands=brandResponse.data
      const nextZones=zoneResponse.data
      const chainById=new Map(nextChains.map(chain=>[chain.chainId,chain]))
      const brandById=new Map(nextBrands.map(brand=>[brand.brandId,brand]))
      const zoneById=new Map(nextZones.map(zone=>[zone.subzoneId,zone]))
      const clientById=new Map(clientResponse.data.map(client=>[client.clientId,client]))

      setGroups(nextGroups)
      setChains(nextChains)
      setBrands(nextBrands)
      setZones(nextZones)
      const nextPayments={}
      paymentResponse.data.filter(payment=>String(payment.status).toUpperCase()==='RECORDED').forEach(payment=>{
        if(payment.estimateId){
          nextPayments[payment.estimateId]=(nextPayments[payment.estimateId]||0)+Number(payment.amount||0)
        }
      })
      setPaymentsByEstimate(nextPayments)
      setInvoiceByEstimate(Object.fromEntries(invoiceResponse.data.filter(invoice=>invoice.active).map(invoice=>[invoice.estimateId,invoice])))
      setItems(estimateResponse.data.map(estimate=>{
        const chain=chainById.get(estimate.chainId)
        const client=clientById.get(estimate.clientId)
        const resolvedGroupId=estimate.groupId??chain?.groupId??client?.groupId
        const resolvedBrandId=estimate.brandId??client?.brandId
        const brand=brandById.get(resolvedBrandId)
        const resolvedSubzoneId=estimate.subzoneId??client?.subzoneId
        const zone=zoneById.get(resolvedSubzoneId)
        const amount=estimate.totalCost??estimate.totalAmount??estimate.subtotal??0
        const quantity=estimate.qty??1
        return {
          ...estimate,
          groupId:resolvedGroupId,
          groupName:estimate.groupName||nextGroups.find(group=>group.groupId===resolvedGroupId)?.groupName,
          brandId:resolvedBrandId,
          brandName:estimate.brandName||brand?.brandName,
          subzoneId:resolvedSubzoneId,
          zoneName:estimate.zoneName||zone?.subzoneName,
          service:estimate.service||estimate.description||'',
          qty:quantity,
          costPerUnit:estimate.costPerUnit??Number(amount)/quantity,
          totalCost:amount,
          deliveryDate:estimate.deliveryDate||estimate.validUntil||'',
          deliveryDetails:estimate.deliveryDetails||''
        }
      }))
      setError('')
    }catch(error){
      setError(messageFor(error,'Unable to load estimates and hierarchy data. Check your connection.'))
    }finally{
      setLoading(false)
    }
  }

  useEffect(()=>{load()},[])

  function resetForm(){
    setService('')
    setGroupId('')
    setChainId('')
    setBrandId('')
    setSubzoneId('')
    setQty('')
    setCostPerUnit('')
    setDeliveryDate('')
    setDeliveryDetails('')
    setEditing(null)
  }

  function startEditing(estimate){
    setEditing(estimate)
    setService(estimate.service||'')
    setGroupId(estimate.groupId?String(estimate.groupId):'')
    setChainId(estimate.chainId?String(estimate.chainId):'')
    setBrandId(estimate.brandId?String(estimate.brandId):'')
    setSubzoneId(estimate.subzoneId?String(estimate.subzoneId):'')
    setQty(String(estimate.qty||''))
    setCostPerUnit(String(estimate.costPerUnit??''))
    setDeliveryDate(estimate.deliveryDate||'')
    setDeliveryDetails(estimate.deliveryDetails||'')
    setError('')
  }

  async function save(event){
    event.preventDefault()
    setError('')
    const details={
      groupId:Number(groupId),
      chainId:Number(chainId),
      brandId:Number(brandId),
      subzoneId:Number(subzoneId),
      service,
      qty:Number(qty),
      costPerUnit:Number(costPerUnit),
      deliveryDate,
      deliveryDetails
    }
    try{
      if(editing){
        await api.put(`/estimates/${editing.estimateId}`,details)
      }else{
        await api.post('/estimates',details)
      }
      resetForm()
      await load()
    }catch(error){
      setError(messageFor(error,'Could not save estimate. Check the selected hierarchy and estimate details.'))
    }
  }

  async function setActive(estimate,active){
    if(!active&&!window.confirm(`Delete estimate ${estimate.estimateNumber}? This will deactivate it without removing invoice references.`))return
    setError('')
    try{
      if(active){
        await api.put(`/estimates/${estimate.estimateId}/status`,{active:true})
      }else{
        await api.delete(`/estimates/${estimate.estimateId}`)
      }

      async function recordPayment(event){
        event.preventDefault()
        if(!paymentEstimate)return
        setError('')
        try{
          await api.post('/payments',{
            estimateId:paymentEstimate.estimateId,
            amount:Number(paymentAmount),
            paymentDate,
            paymentMethod,
            referenceNumber:paymentReference
          })
          setPaymentEstimate(null)
          setPaymentAmount('')
          setPaymentMethod('')
          setPaymentReference('')
          await load()
        }catch(error){
          setError(messageFor(error,'Could not record payment. The payment may exceed the remaining estimate amount.'))
        }
      }
      await load()
    }catch(error){
      setError(messageFor(error,'Could not update estimate status.'))
    }
  }

  const activeGroups=groups.filter(group=>group.active)
  const activeChains=chains.filter(chain=>chain.active&&String(chain.groupId)===groupId)
  const activeBrands=brands.filter(brand=>brand.active&&String(brand.chainId)===chainId)
  const activeZones=zones.filter(zone=>zone.active&&String(zone.brandId)===brandId)
  const groupNames=new Map(groups.map(group=>[group.groupId,group.groupName]))
  const chainNames=new Map(chains.map(chain=>[chain.chainId,chain.companyName]))
  const brandNames=new Map(brands.map(brand=>[brand.brandId,brand.brandName]))
  const visibleItems=items.filter(estimate=>
    (!filterGroup||String(estimate.groupId)===filterGroup)&&
    (!filterChain||String(estimate.chainId)===filterChain)&&
    (!filterBrand||String(estimate.brandId)===filterBrand)
  )
  const activeEstimates=items.filter(estimate=>estimate.active)
  const totalEstimateValue=activeEstimates.reduce((sum,estimate)=>sum+Number(estimate.totalCost||0),0)
  const estimatedAmount=Number(qty||0)*Number(costPerUnit||0)

  return <>
    <div className="page-title">
      <div><span className="eyebrow">SALES PIPELINE</span><h1>Manage Estimates</h1><p>Create and track estimates linked to a group, company, brand, and zone.</p></div>
    </div>
    {error&&<div className="notice" role="alert">{error}</div>}
    <div className="stat-grid estimate-stat-grid">
      <article className="stat-card"><div className="stat-top"><span>Total Estimate Value</span></div><strong>₹{money(totalEstimateValue)}</strong><small>{activeEstimates.length} active estimates</small></article>
    </div>
    <div className="panel">
      <h2>{editing?'Update Estimate':'Create Estimate'}</h2>
      <form className="form-grid estimate-form" onSubmit={save}>
        <label>Select Group<select required value={groupId} onChange={event=>{setGroupId(event.target.value);setChainId('');setBrandId('');setSubzoneId('')}}><option value="">Select active group</option>{activeGroups.map(group=><option key={group.groupId} value={group.groupId}>{group.groupName}</option>)}</select></label>
        <label>Select Company / Chain ID<select required value={chainId} onChange={event=>{setChainId(event.target.value);setBrandId('');setSubzoneId('')}}><option value="">Select company</option>{activeChains.map(chain=><option key={chain.chainId} value={chain.chainId}>{chain.companyName} (ID {chain.chainId})</option>)}</select></label>
        <label>Select Brand<select required value={brandId} onChange={event=>{setBrandId(event.target.value);setSubzoneId('')}}><option value="">Select brand</option>{activeBrands.map(brand=><option key={brand.brandId} value={brand.brandId}>{brand.brandName}</option>)}</select></label>
        <label>Select Zone<select required value={subzoneId} onChange={event=>setSubzoneId(event.target.value)}><option value="">Select zone</option>{activeZones.map(zone=><option key={zone.subzoneId} value={zone.subzoneId}>{zone.subzoneName}</option>)}</select></label>
        <label>Service Provided<input required maxLength="100" placeholder="Describe the service" value={service} onChange={event=>setService(event.target.value)}/></label>
        <label>Total Quantity / Units<input required type="number" min="1" step="1" value={qty} onChange={event=>setQty(event.target.value)} placeholder="Enter quantity"/></label>
        <label>Cost Per Unit (₹)<input required type="number" min="0" step="0.01" value={costPerUnit} onChange={event=>setCostPerUnit(event.target.value)} placeholder="Enter cost per unit"/></label>
        <label>Estimated Amount (₹)<input readOnly value={qty&&costPerUnit?money(estimatedAmount):''} placeholder="Calculated automatically"/></label>
        <label>Expected Delivery Date<input required type="date" value={deliveryDate} onChange={event=>setDeliveryDate(event.target.value)}/></label>
        <label className="delivery-details-label">Other Delivery Details<textarea maxLength="100" rows="3" placeholder="Delivery address or other details" value={deliveryDetails} onChange={event=>setDeliveryDetails(event.target.value)}/></label>
        <div className="estimate-form-actions"><button className="primary"><Plus size={16}/>{editing?'Update and Save Estimate':'Create and Save Estimate'}</button>{editing&&<button type="button" className="secondary" onClick={resetForm}>Cancel</button>}</div>
      </form>
    </div>
    <div className="panel">
      {paymentEstimate&&<div className="payment-entry">
        <div><h2>Record payment for {paymentEstimate.estimateNumber}</h2><p>Amount due: ₹{money(Number(paymentEstimate.totalCost||0)-(paymentsByEstimate[paymentEstimate.estimateId]||0))}</p></div>
        <form className="payment-form" onSubmit={recordPayment}>
          <label>Amount received (₹)<input required type="number" min="0.01" step="0.01" max={Math.max(0,Number(paymentEstimate.totalCost||0)-(paymentsByEstimate[paymentEstimate.estimateId]||0))} value={paymentAmount} onChange={event=>setPaymentAmount(event.target.value)}/></label>
          <label>Payment date<input required type="date" max={new Date().toISOString().slice(0,10)} value={paymentDate} onChange={event=>setPaymentDate(event.target.value)}/></label>
          <label>Payment method<input maxLength="40" placeholder="e.g. Bank transfer" value={paymentMethod} onChange={event=>setPaymentMethod(event.target.value)}/></label>
          <label>Reference number<input maxLength="100" placeholder="Optional reference" value={paymentReference} onChange={event=>setPaymentReference(event.target.value)}/></label>
          <div className="payment-form-actions"><button className="primary" disabled={Number(paymentEstimate.totalCost||0)-(paymentsByEstimate[paymentEstimate.estimateId]||0)<=0}><CreditCard size={16}/>Record Payment</button><button type="button" className="secondary" onClick={()=>setPaymentEstimate(null)}>Cancel</button></div>
        </form>
      </div>}
      <div className="table-head estimate-table-head">
        <h2>Estimate register <span className="count">{visibleItems.length}</span></h2>
        <div className="estimate-filters">
          <label>Filter by Brand<select aria-label="Filter estimates by brand" value={filterBrand} onChange={event=>setFilterBrand(event.target.value)}><option value="">All brands</option>{brands.map(brand=><option key={brand.brandId} value={brand.brandId}>{brand.brandName}</option>)}</select></label>
          <label>Filter by Group<select aria-label="Filter estimates by group" value={filterGroup} onChange={event=>setFilterGroup(event.target.value)}><option value="">All groups</option>{groups.map(group=><option key={group.groupId} value={group.groupId}>{group.groupName}</option>)}</select></label>
          <label>Filter by Company<select aria-label="Filter estimates by company" value={filterChain} onChange={event=>setFilterChain(event.target.value)}><option value="">All companies</option>{chains.map(chain=><option key={chain.chainId} value={chain.chainId}>{chain.companyName}</option>)}</select></label>
        </div>
      </div>
      <div className="table-wrap"><table><thead><tr><th>Sr. No.</th><th>Group</th><th>Chain ID</th><th>Brand</th><th>Zone</th><th>Service</th><th>Units</th><th>Price / Unit</th><th>Total</th><th>Delivery</th><th>Status</th><th>Actions</th></tr></thead>
        <tbody>
          {visibleItems.map((estimate,index)=><tr key={estimate.estimateId}>
            <td>{index+1}</td>
            <td>{estimate.groupName||groupNames.get(estimate.groupId)||'—'}</td>
            <td>{chainNames.get(estimate.chainId)||estimate.chainId}</td>
            <td>{estimate.brandName||brandNames.get(estimate.brandId)||'—'}</td>
            <td>{estimate.zoneName||'—'}</td>
            <td><b>{estimate.service||'—'}</b><small>{estimate.estimateNumber}</small></td>
            <td>{estimate.qty??'—'}</td>
            <td>₹{money(estimate.costPerUnit)}</td>
            <td>₹{money(estimate.totalCost)}</td>
            <td>{estimate.deliveryDate||'—'}</td>
            <td><span className={estimate.active?'status-active':'status-inactive'}>{estimate.active?'Active':'Inactive'}</span></td>
            <td className="group-actions">
              {estimate.active&&!invoiceByEstimate[estimate.estimateId]&&<button className="icon-btn" aria-label={`Record payment for ${estimate.estimateNumber}`} title="Record payment" disabled={Number(estimate.totalCost||0)-(paymentsByEstimate[estimate.estimateId]||0)<=0} onClick={()=>{setPaymentEstimate(estimate);setPaymentAmount('');setPaymentDate(new Date().toISOString().slice(0,10));setPaymentMethod('');setPaymentReference('')}}><CreditCard size={16}/></button>}
              {estimate.active&&Number(paymentsByEstimate[estimate.estimateId]||0)>0&&!invoiceByEstimate[estimate.estimateId]&&<button className="icon-btn" aria-label={`Generate invoice for ${estimate.estimateNumber}`} title="Generate invoice" onClick={()=>navigate(`/invoices/create/${estimate.estimateId}`)}><FilePlus2 size={16}/></button>}
              {invoiceByEstimate[estimate.estimateId]&&<span className="status-active">Invoiced</span>}
              <button className="icon-btn" aria-label={`Edit estimate ${estimate.estimateNumber}`} title="Edit estimate" onClick={()=>startEditing(estimate)}><Pencil size={16}/></button>
              {estimate.active
                ?<button className="icon-btn danger" aria-label={`Delete estimate ${estimate.estimateNumber}`} title="Delete estimate" onClick={()=>setActive(estimate,false)}><Trash2 size={16}/></button>
                :<button className="icon-btn restore" aria-label={`Reactivate estimate ${estimate.estimateNumber}`} title="Reactivate estimate" onClick={()=>setActive(estimate,true)}><RotateCcw size={16}/></button>}
            </td>
          </tr>)}
          {!loading&&!visibleItems.length&&<tr><td colSpan="12" className="empty">{items.length?'No estimates match the selected filters.':'No estimates created yet.'}</td></tr>}
          {loading&&<tr><td colSpan="12" className="empty">Loading estimates...</td></tr>}
        </tbody>
      </table></div>
    </div>
  </>
}
