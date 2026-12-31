import {useEffect,useMemo,useState} from 'react'
import {useLocation} from 'react-router-dom'
import api from '../api'
import {CreditCard,Download,Mail, Pencil,RotateCcw,Search,Trash2,X} from 'lucide-react'

function messageFor(error,fallback){
  return error.response?.data?.message||error.message||fallback
}

function money(value){
  return Number(value||0).toLocaleString('en-IN',{minimumFractionDigits:2,maximumFractionDigits:2})
}

function downloadBlob(blob,name){
  const url=URL.createObjectURL(blob)
  const link=document.createElement('a')
  link.href=url
  link.download=name
  document.body.appendChild(link)
  link.click()
  link.remove()
  window.setTimeout(()=>URL.revokeObjectURL(url),1000)
}

export default function Invoices(){
  const location=useLocation()
  const [items,setItems]=useState([])
  const [query,setQuery]=useState('')
  const [editing,setEditing]=useState(null)
  const [email,setEmail]=useState('')
  const [paymentInvoice,setPaymentInvoice]=useState(null)
  const [paymentAmount,setPaymentAmount]=useState('')
  const [paymentDate,setPaymentDate]=useState(new Date().toISOString().slice(0,10))
  const [paymentMethod,setPaymentMethod]=useState('')
  const [paymentReference,setPaymentReference]=useState('')
  const [notice,setNotice]=useState(location.state?.notice||'')
  const [error,setError]=useState('')
  const [loading,setLoading]=useState(true)

  async function load(){
    try{
      const response=await api.get('/invoices')
      setItems(response.data)
      setError('')
    }catch(error){
      setError(messageFor(error,'Unable to load invoices. Check your connection.'))
    }finally{
      setLoading(false)
    }
  }

  useEffect(()=>{load()},[])

  async function saveEmail(event){
    event.preventDefault()
    try{
      await api.put(`/invoices/${editing.invoiceId}`,{emailId:email})
      setEditing(null)
      setNotice('Invoice email address updated.')
      await load()
    }catch(error){
      setError(messageFor(error,'Could not update invoice email address.'))
    }
  }

  async function changeActive(invoice,active){
    if(!active&&!window.confirm(`Deactivate invoice ${invoice.invoiceNumber}?`))return
    try{
      if(active)await api.put(`/invoices/${invoice.invoiceId}/status`,{active:true})
      else await api.delete(`/invoices/${invoice.invoiceId}`)
      setNotice(active?'Invoice reactivated.':'Invoice deactivated.')
      await load()
    }catch(error){
      setError(messageFor(error,'Could not update invoice status.'))
    }
  }

  async function download(invoice){
    try{
      const response=await api.get(`/invoices/${invoice.invoiceId}/pdf`,{responseType:'blob'})
      downloadBlob(response.data,`${invoice.invoiceNumber}.pdf`)
    }catch(error){
      setError(messageFor(error,'Could not download the invoice PDF.'))
    }
  }

  async function resend(invoice){
    try{
      const response=await api.post(`/invoices/${invoice.invoiceId}/email`)
      setNotice(response.data.message)
    }catch(error){
      setError(messageFor(error,'Could not send the invoice email.'))
    }
  }

  async function recordPayment(event){
    event.preventDefault()
    if(!paymentInvoice)return
    try{
      await api.post('/payments',{
        invoiceId:paymentInvoice.invoiceId,
        amount:Number(paymentAmount),
        paymentDate,
        paymentMethod,
        referenceNumber:paymentReference
      })
      setPaymentInvoice(null)
      setPaymentAmount('')
      setPaymentMethod('')
      setPaymentReference('')
      setNotice('Payment recorded.')
      await load()
    }catch(error){
      setError(messageFor(error,'Could not record payment. The amount may exceed the invoice balance.'))
    }
  }

  const filtered=useMemo(()=>{
    const term=query.trim().toLowerCase()
    if(!term)return items
    return items.filter(invoice=>[
      invoice.invoiceNumber,invoice.estimateId,invoice.chainId,invoice.companyName
    ].some(value=>String(value??'').toLowerCase().includes(term)))
  },[items,query])
  const activeItems=items.filter(invoice=>invoice.active)
  const totalValue=activeItems.reduce((sum,invoice)=>sum+Number(invoice.amountPayable||0),0)
  const totalBalance=activeItems.reduce((sum,invoice)=>sum+Number(invoice.balance||0),0)

  return <>
    <div className="page-title">
      <div><span className="eyebrow">SALES OPERATIONS</span><h1>Manage Invoices</h1><p>Find, download, email, and manage invoices generated from estimates.</p></div>
    </div>
    {notice&&<div className="notice invoice-notice" role="status">{notice}<button aria-label="Dismiss notice" onClick={()=>setNotice('')}><X size={15}/></button></div>}
    {error&&<div className="notice" role="alert">{error}</div>}
    <div className="stat-grid invoice-stat-grid">
      <article className="stat-card"><div className="stat-top"><span>Total Invoices</span></div><strong>{activeItems.length}</strong><small>Active invoices</small></article>
      <article className="stat-card"><div className="stat-top"><span>Amount Payable</span></div><strong>₹{money(totalValue)}</strong><small>Across active invoices</small></article>
      <article className="stat-card"><div className="stat-top"><span>Outstanding Balance</span></div><strong>₹{money(totalBalance)}</strong><small>Remaining amount due</small></article>
    </div>
    {paymentInvoice&&<div className="panel payment-entry">
      <div className="payment-entry-head"><div><h2>Record payment for {paymentInvoice.invoiceNumber}</h2><p>Remaining balance: ₹{money(paymentInvoice.balance)}</p></div><button className="icon-btn" aria-label="Close payment form" onClick={()=>setPaymentInvoice(null)}><X size={17}/></button></div>
      <form className="payment-form" onSubmit={recordPayment}>
        <label>Amount received (₹)<input required type="number" min="0.01" step="0.01" max={Number(paymentInvoice.balance||0)} value={paymentAmount} onChange={event=>setPaymentAmount(event.target.value)}/></label>
        <label>Payment date<input required type="date" max={new Date().toISOString().slice(0,10)} value={paymentDate} onChange={event=>setPaymentDate(event.target.value)}/></label>
        <label>Payment method<input maxLength="40" placeholder="e.g. Bank transfer" value={paymentMethod} onChange={event=>setPaymentMethod(event.target.value)}/></label>
        <label>Reference number<input maxLength="100" placeholder="Optional reference" value={paymentReference} onChange={event=>setPaymentReference(event.target.value)}/></label>
        <div className="payment-form-actions"><button className="primary"><CreditCard size={16}/>Record Payment</button><button type="button" className="secondary" onClick={()=>setPaymentInvoice(null)}>Cancel</button></div>
      </form>
    </div>}
    <div className="panel">
      <div className="table-head invoice-table-head">
        <h2>Invoice register <span className="count">{filtered.length}</span></h2>
        <label className="search"><Search size={16}/><input aria-label="Search invoices" placeholder="Invoice no, estimate, chain, company" value={query} onChange={event=>setQuery(event.target.value)}/></label>
      </div>
      <div className="table-wrap"><table><thead><tr><th>Sr. No.</th><th>Invoice No.</th><th>Estimate ID</th><th>Chain ID</th><th>Company</th><th>Service Details</th><th>Qty</th><th>Price / Qty</th><th>Total</th><th>Paid</th><th>Balance</th><th>Email</th><th>Status</th><th>Actions</th></tr></thead>
        <tbody>
          {filtered.map((invoice,index)=><tr key={invoice.invoiceId}>
            <td>{index+1}</td><td><b>{invoice.invoiceNumber}</b><small>{invoice.invoiceDate||'—'}</small></td>
            <td>{invoice.estimateId??'—'}</td><td>{invoice.chainId??'—'}</td><td>{invoice.companyName||'—'}{invoice.gstnNo&&<small>GSTIN: {invoice.gstnNo}</small>}</td>
            <td>{invoice.serviceDetails||'—'}</td><td>{invoice.qty??'—'}</td><td>₹{money(invoice.costPerQty)}</td><td>₹{money(invoice.amountPayable)}</td>
            <td>₹{money(invoice.amountPaid)}</td><td>₹{money(invoice.balance)}</td>
            <td>{editing?.invoiceId===invoice.invoiceId
              ?<form className="invoice-inline-email" onSubmit={saveEmail}><input required type="email" maxLength="50" aria-label="Invoice email address" value={email} onChange={event=>setEmail(event.target.value)}/><button className="primary">Save</button><button type="button" className="secondary" onClick={()=>setEditing(null)}>Cancel</button></form>
              :invoice.emailId||'—'}</td>
            <td><span className={invoice.active?'status-active':'status-inactive'}>{invoice.active?invoice.status:'Inactive'}</span></td>
            <td className="group-actions invoice-actions">
              <button className="icon-btn" aria-label={`Download ${invoice.invoiceNumber}`} title="Download PDF" onClick={()=>download(invoice)}><Download size={16}/></button>
              {invoice.active&&<button className="icon-btn" aria-label={`Email ${invoice.invoiceNumber}`} title="Send invoice email" onClick={()=>resend(invoice)}><Mail size={16}/></button>}
              {invoice.active&&<button className="icon-btn" aria-label={`Record payment for ${invoice.invoiceNumber}`} title="Record payment" disabled={Number(invoice.balance||0)<=0} onClick={()=>{setPaymentInvoice(invoice);setPaymentAmount('');setPaymentDate(new Date().toISOString().slice(0,10));setPaymentMethod('');setPaymentReference('')}}><CreditCard size={16}/></button>}
              {invoice.active&&<button className="icon-btn" aria-label={`Edit email for ${invoice.invoiceNumber}`} title="Edit email" onClick={()=>{setEditing(invoice);setEmail(invoice.emailId||'')}}><Pencil size={16}/></button>}
              {invoice.active
                ?<button className="icon-btn danger" aria-label={`Delete ${invoice.invoiceNumber}`} title="Delete invoice" onClick={()=>changeActive(invoice,false)}><Trash2 size={16}/></button>
                :<button className="icon-btn restore" aria-label={`Reactivate ${invoice.invoiceNumber}`} title="Reactivate invoice" onClick={()=>changeActive(invoice,true)}><RotateCcw size={16}/></button>}
            </td>
          </tr>)}
          {!loading&&!filtered.length&&<tr><td colSpan="14" className="empty">{items.length?'No invoices match your search.':'No invoices generated yet. Generate an invoice from the Estimates page.'}</td></tr>}
          {loading&&<tr><td colSpan="14" className="empty">Loading invoices...</td></tr>}
        </tbody>
      </table></div>
    </div>
  </>
}
