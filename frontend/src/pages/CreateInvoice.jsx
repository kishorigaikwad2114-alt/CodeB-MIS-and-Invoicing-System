import {useEffect,useState} from 'react'
import {Link,useNavigate,useParams} from 'react-router-dom'
import {ArrowLeft,Download,Receipt} from 'lucide-react'
import api from '../api'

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

export default function CreateInvoice(){
  const {estimateId}=useParams()
  const navigate=useNavigate()
  const [estimate,setEstimate]=useState(null)
  const [company,setCompany]=useState(null)
  const [amountPaid,setAmountPaid]=useState(0)
  const [email,setEmail]=useState('')
  const [error,setError]=useState('')
  const [loading,setLoading]=useState(true)
  const [saving,setSaving]=useState(false)

  useEffect(()=>{
    async function load(){
      try{
        const [estimatesResponse,chainsResponse,paymentsResponse,invoicesResponse]=await Promise.all([
          api.get('/estimates'),api.get('/chains'),api.get('/payments'),api.get('/invoices')
        ])
        const selected=estimatesResponse.data.find(item=>String(item.estimateId)===estimateId)
        if(!selected)throw new Error('Estimate not found.')
        if(invoicesResponse.data.some(invoice=>invoice.active&&invoice.estimateId===selected.estimateId)){
          throw new Error('An active invoice already exists for this estimate.')
        }
        const paid=paymentsResponse.data
          .filter(payment=>payment.estimateId===selected.estimateId&&String(payment.status).toUpperCase()==='RECORDED')
          .reduce((total,payment)=>total+Number(payment.amount||0),0)
        if(paid<=0)throw new Error('Record a payment against this estimate before generating an invoice.')
        setEstimate(selected)
        setCompany(chainsResponse.data.find(chain=>chain.chainId===selected.chainId)||null)
        setAmountPaid(paid)
      }catch(error){
        setError(messageFor(error,'Unable to load estimate information.'))
      }finally{
        setLoading(false)
      }
    }
    load()
  },[estimateId])

  async function generate(event){
    event.preventDefault()
    if(!estimate)return
    setSaving(true)
    setError('')
    try{
      const response=await api.post(`/invoices/from-estimate/${estimate.estimateId}`,{emailId:email})
      const invoice=response.data.invoice
      let notice=response.data.message
      try{
        const pdfResponse=await api.get(`/invoices/${invoice.invoiceId}/pdf`,{responseType:'blob'})
        downloadBlob(pdfResponse.data,`${invoice.invoiceNumber}.pdf`)
      }catch(pdfError){
        notice+=` PDF download failed (${messageFor(pdfError,'check your connection')}); the invoice is saved and can be downloaded from Manage Invoices.`
      }
      navigate('/invoices',{replace:true,state:{notice,emailSent:response.data.emailSent}})
    }catch(error){
      setError(messageFor(error,'Invoice generation failed. Check the payment and estimate details.'))
    }finally{
      setSaving(false)
    }
  }

  const payable=Number(estimate?.totalCost??estimate?.totalAmount??0)
  const balance=Math.max(0,payable-amountPaid)

  if(loading)return <div className="panel">Loading estimate...</div>

  return <>
    <div className="page-title">
      <div><span className="eyebrow">INVOICE WORKFLOW</span><h1>Create Invoice</h1><p>Review estimate details and send the invoice to the customer.</p></div>
      <Link className="secondary invoice-back" to="/estimates"><ArrowLeft size={16}/>Back to Estimates</Link>
    </div>
    {error&&<div className="notice" role="alert">{error}</div>}
    {!estimate?<div className="panel"><p>Invoice cannot be generated for this estimate.</p><Link to="/estimates">Return to estimates</Link></div>:
      <div className="panel invoice-create-panel">
        <h2><Receipt size={18}/> Invoice preview</h2>
        <div className="invoice-details-grid">
          <div><small>Invoice number</small><b>Assigned automatically</b></div>
          <div><small>Estimate</small><b>{estimate.estimateNumber} (ID {estimate.estimateId})</b></div>
          <div><small>Chain ID / Company</small><b>{estimate.chainId} / {company?.companyName||'—'}</b></div>
          <div><small>Service provided</small><b>{estimate.service||estimate.description||'—'}</b></div>
          <div><small>Quantity</small><b>{estimate.qty??'—'}</b></div>
          <div><small>Cost per quantity</small><b>₹{money(estimate.costPerUnit)}</b></div>
          <div><small>Amount payable</small><b>₹{money(payable)}</b></div>
          <div><small>Amount paid</small><b>₹{money(amountPaid)}</b></div>
          <div><small>Balance</small><b>₹{money(balance)}</b></div>
          <div><small>Delivery date</small><b>{estimate.deliveryDate||'—'}</b></div>
          <div className="invoice-detail-wide"><small>Other delivery details</small><b>{estimate.deliveryDetails||'—'}</b></div>
        </div>
        <form className="invoice-email-form" onSubmit={generate}>
          <label>Enter Email ID<input required type="email" maxLength="50" value={email} onChange={event=>setEmail(event.target.value)} placeholder="customer@example.com"/></label>
          <button className="primary" disabled={saving}><Download size={16}/>{saving?'Generating...':'Generate and Download Invoice'}</button>
        </form>
        <p className="invoice-note">Invoice details are generated from the estimate and recorded payments. Configure SMTP to email the PDF automatically.</p>
      </div>}
  </>
}
