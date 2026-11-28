import { useEffect, useState } from 'react'
import { Routes, Route, Link, useNavigate } from 'react-router-dom'
import { BookOpen, LayoutDashboard, Users, ArrowLeftRight, LogOut, Search, Plus, Library, Menu, X } from 'lucide-react'
import api from './api'

function App(){
 const [user,setUser]=useState(null),[books,setBooks]=useState([]),[students,setStudents]=useState([]),[txs,setTxs]=useState([]),[query,setQuery]=useState(''),[error,setError]=useState(''),[mobile,setMobile]=useState(false)
 const nav=useNavigate()
 const load=async()=>{try{const [b]=await Promise.all([api.get('/books')]);setBooks(b.data)}catch(e){setError(e.response?.data?.message||'Could not load books')}}
 const loadAdmin=async()=>{try{const [s,t]=await Promise.all([api.get('/students'),api.get('/transactions')]);setStudents(s.data);setTxs(t.data)}catch{}}
 useEffect(()=>{const token=localStorage.getItem('library_token');if(token)api.get('/auth/me').then(r=>setUser(r.data)).catch(()=>localStorage.removeItem('library_token'));load()},[])
 useEffect(()=>{if(user?.role!=='STUDENT')loadAdmin()},[user])
 const login=async(e)=>{e.preventDefault();setError('');try{const r=await api.post('/auth/login',Object.fromEntries(new FormData(e.currentTarget)));localStorage.setItem('library_token',r.data.token);setUser(r.data.user);nav('/')}catch(e){setError(e.response?.data?.message||'Login failed')}}
 const register=async(e)=>{e.preventDefault();setError('');try{await api.post('/auth/register',Object.fromEntries(new FormData(e.currentTarget)));setError('Account created. Please sign in.');nav('/login')}catch(e){setError(e.response?.data?.message||'Registration failed')}}
 const logout=()=>{localStorage.removeItem('library_token');setUser(null);nav('/')}
 const refresh=async()=>{await load();if(user?.role!=='STUDENT')await loadAdmin()}
 const admin=user&&['ADMIN','LIBRARIAN'].includes(user.role)
 const filtered=books.filter(b=>(b.title+' '+b.author+' '+(b.category||'')).toLowerCase().includes(query.toLowerCase()))
 return <div className="shell">
  <aside className={mobile?'sidebar open':'sidebar'}><div className="brand"><span className="brand-icon"><Library size={21}/></span><span>libra<span className="brand-dot">.</span></span><button className="mobile-close" onClick={()=>setMobile(false)}><X/></button></div>
   <div className="nav-label">WORKSPACE</div><Link onClick={()=>setMobile(false)} to="/" className="nav-item"><LayoutDashboard size={18}/> Overview</Link><Link onClick={()=>setMobile(false)} to="/books" className="nav-item"><BookOpen size={18}/> Book catalogue</Link>
   {admin&&<><div className="nav-label">MANAGEMENT</div><Link onClick={()=>setMobile(false)} to="/students" className="nav-item"><Users size={18}/> Students</Link><Link onClick={()=>setMobile(false)} to="/transactions" className="nav-item"><ArrowLeftRight size={18}/> Transactions</Link></>}
   {user&&<div className="sidebar-bottom"><div className="avatar">{user.name?.[0]?.toUpperCase()}</div><div className="user-meta"><b>{user.name}</b><small>{user.role}</small></div><button className="icon-btn" onClick={logout} title="Sign out"><LogOut size={17}/></button></div>}
   {!user&&<div className="sidebar-bottom"><Link to="/login" className="btn btn-primary full">Sign in</Link></div>}
  </aside>
  <main className="main"><header className="topbar"><button className="icon-btn mobile-menu" onClick={()=>setMobile(true)}><Menu/></button><div><span className="eyebrow">LIBRARY PORTAL</span><div className="top-title">Your knowledge hub</div></div><div className="top-right"><span className="status-dot"></span><span>System online</span></div></header>
   <div className="content">{error&&<div className="alert">{error}<button onClick={()=>setError('')}>×</button></div>}
    <Routes>
     <Route path="/" element={<Dashboard user={user} books={books} students={students} txs={txs} admin={admin} />} />
     <Route path="/login" element={<Auth title="Welcome back" subtitle="Sign in to continue to your library." onSubmit={login} error={error} mode="login"/>}/>
     <Route path="/register" element={<Auth title="Create your account" subtitle="Join your library community." onSubmit={register} mode="register"/>}/>
     <Route path="/books" element={<Books books={filtered} query={query} setQuery={setQuery} admin={admin} refresh={refresh} setError={setError}/>}/>
     <Route path="/students" element={admin?<Students students={students} refresh={refresh} setError={setError}/>:<Forbidden/>}/>
     <Route path="/transactions" element={admin?<Transactions txs={txs} books={books} students={students} refresh={refresh} setError={setError}/>:<Forbidden/>}/>
     <Route path="*" element={<Dashboard user={user} books={books} students={students} txs={txs} admin={admin}/>}/>
    </Routes>
   </div>
  </main>
 </div>
}

function Dashboard({user,books,students,txs,admin}){
 const issued=txs.filter(t=>t.status==='ISSUED').length,overdue=txs.filter(t=>t.status==='ISSUED'&&new Date(t.dueDate)<new Date()).length
 return <><div className="page-heading"><div><div className="eyebrow">OVERVIEW / {admin?'ADMINISTRATION':'DISCOVER'}</div><h1>{user?`Good to see you, ${user.name.split(' ')[0]}`:'Welcome to Libra'}</h1><p>{admin?'Here is what is happening in your library today.':'Explore the collection and find your next read.'}</p></div><Link className="btn btn-primary" to="/books"><BookOpen size={17}/> Explore books</Link></div>
  <div className="hero"><div><div className="hero-kicker">A WORLD OF STORIES</div><h2>Every book opens<br/>a new possibility.</h2><p>Discover, borrow and keep track of your reading journey.</p><Link to="/books" className="hero-link">Browse collection <span>↗</span></Link></div><div className="hero-art"><div className="book-stack"><div className="book b1"></div><div className="book b2"></div><div className="book b3"></div><div className="book b4"></div></div><div className="orb"></div></div></div>
  <div className="section-head"><div><h2>Library at a glance</h2><p>Live overview of your library</p></div></div>
  <div className="stats-grid"><Stat label="Total titles" value={books.length} note="In the catalogue" icon={<BookOpen/>}/><Stat label="Available copies" value={books.reduce((n,b)=>n+b.availableCopies,0)} note="Ready to borrow" icon={<Library/>}/>{admin&&<><Stat label="Registered students" value={students.length} note="Library members" icon={<Users/>}/><Stat label="Books on loan" value={issued} note={`${overdue} overdue`} icon={<ArrowLeftRight/>}/></>}</div>
  <div className="section-head"><div><h2>Recently added</h2><p>Fresh additions to the catalogue</p></div><Link to="/books" className="text-link">View all →</Link></div>
  <div className="book-grid">{books.slice(0,4).map((b,i)=><BookCard key={b.id} book={b} i={i}/>)}</div>
 </>}
function Stat({label,value,note,icon}){return <div className="stat-card"><div className="stat-top"><span>{label}</span><span className="stat-icon">{icon}</span></div><strong>{value}</strong><small>{note}</small></div>}
function BookCard({book,i=0}){return <div className="book-card"><div className={`cover cover-${i%4}`}><BookOpen size={30}/><span>{(book.category||'GENERAL').toUpperCase()}</span></div><div className="book-info"><h3>{book.title}</h3><p>{book.author}</p><div className="book-foot"><span className={book.availableCopies>0?'available':'unavailable'}>{book.availableCopies>0?'Available':'Checked out'}</span><small>{book.availableCopies}/{book.totalCopies} copies</small></div></div></div>}
function Books({books,query,setQuery,admin,refresh,setError}){
 const [show,setShow]=useState(false),[edit,setEdit]=useState(null)
 const save=async(e)=>{e.preventDefault();const d=Object.fromEntries(new FormData(e.currentTarget));d.totalCopies=Number(d.totalCopies);try{if(edit)await api.put(`/books/${edit.id}`,d);else await api.post('/books',d);setShow(false);setEdit(null);refresh()}catch(e){setError(e.response?.data?.message||'Could not save book')}}
 const remove=async(id)=>{if(!confirm('Delete this book?'))return;try{await api.delete(`/books/${id}`);refresh()}catch(e){setError(e.response?.data?.message||'Could not delete book')}}
 return <><div className="page-heading"><div><div className="eyebrow">COLLECTION</div><h1>Book catalogue</h1><p>Search and discover books in your library.</p></div>{admin&&<button className="btn btn-primary" onClick={()=>{setEdit(null);setShow(true)}}><Plus size={17}/> Add a book</button>}</div>
  <div className="toolbar"><div className="searchbox"><Search size={18}/><input placeholder="Search by title, author or category..." value={query} onChange={e=>setQuery(e.target.value)}/></div><span className="muted">{books.length} results</span></div>
  <div className="book-grid">{books.map((b,i)=><div key={b.id}><BookCard book={b} i={i}/>{admin&&<div className="card-actions"><button onClick={()=>{setEdit(b);setShow(true)}}>Edit</button><button className="danger-text" onClick={()=>remove(b.id)}>Delete</button></div>}</div>)}</div>
  {!books.length&&<div className="empty">No books found. Try a different search.</div>}
  {show&&<Modal title={edit?'Edit book':'Add a book'} close={()=>setShow(false)}><form className="form-grid" onSubmit={save}><Field name="title" label="Book title" required defaultValue={edit?.title}/><Field name="author" label="Author" required defaultValue={edit?.author}/><Field name="isbn" label="ISBN" defaultValue={edit?.isbn}/><Field name="category" label="Category" defaultValue={edit?.category}/><Field name="totalCopies" label="Total copies" type="number" required defaultValue={edit?.totalCopies??1}/><button className="btn btn-primary form-submit">Save book</button></form></Modal>}
 </>}
function Students({students,refresh,setError}){
 const [show,setShow]=useState(false)
 const save=async(e)=>{e.preventDefault();const d=Object.fromEntries(new FormData(e.currentTarget));try{await api.post('/students',d);setShow(false);refresh()}catch(e){setError(e.response?.data?.message||'Could not add student')}}
 const remove=async(id)=>{if(confirm('Delete this student record?'))try{await api.delete(`/students/${id}`);refresh()}catch(e){setError(e.response?.data?.message||'Could not delete student')}}
 return <><div className="page-heading"><div><div className="eyebrow">MANAGEMENT</div><h1>Students</h1><p>Manage registered library members.</p></div><button className="btn btn-primary" onClick={()=>setShow(true)}><Plus size={17}/> Add student</button></div><div className="table-wrap"><table><thead><tr><th>STUDENT</th><th>EMAIL</th><th>DEPARTMENT</th><th>PHONE</th><th></th></tr></thead><tbody>{students.map(s=><tr key={s.id}><td><b>{s.name}</b></td><td>{s.email}</td><td>{s.department||'—'}</td><td>{s.phone||'—'}</td><td><button className="danger-text" onClick={()=>remove(s.id)}>Delete</button></td></tr>)}</tbody></table>{!students.length&&<div className="empty">No student records yet.</div>}</div>{show&&<Modal title="Add student" close={()=>setShow(false)}><form className="form-grid" onSubmit={save}><Field name="name" label="Full name" required/><Field name="email" label="Email" type="email" required/><Field name="phone" label="Phone"/><Field name="department" label="Department"/><button className="btn btn-primary form-submit">Save student</button></form></Modal>}</>
}
function Transactions({txs,books,students,refresh,setError}){
 const [show,setShow]=useState(false)
 const issue=async(e)=>{e.preventDefault();const d=Object.fromEntries(new FormData(e.currentTarget));try{await api.post('/transactions/issue',d);setShow(false);refresh()}catch(e){setError(e.response?.data?.message||'Could not issue book')}}
 const giveBack=async(id)=>{try{await api.post(`/transactions/${id}/return`);refresh()}catch(e){setError(e.response?.data?.message||'Could not return book')}}
 return <><div className="page-heading"><div><div className="eyebrow">CIRCULATION</div><h1>Transactions</h1><p>Track issues, returns and overdue items.</p></div><button className="btn btn-primary" onClick={()=>setShow(true)}><Plus size={17}/> Issue a book</button></div><div className="table-wrap"><table><thead><tr><th>BOOK / STUDENT</th><th>ISSUED</th><th>DUE DATE</th><th>STATUS</th><th>FINE</th><th></th></tr></thead><tbody>{txs.map(t=><tr key={t.id}><td><b>{t.bookTitle}</b><small className="cell-sub">{t.studentName}</small></td><td>{t.issueDate}</td><td>{t.dueDate}</td><td><span className={`pill ${t.status==='ISSUED'?'pill-blue':'pill-green'}`}>{t.status}</span></td><td>₹{t.fine||0}</td><td>{t.status==='ISSUED'&&<button className="text-link" onClick={()=>giveBack(t.id)}>Return</button>}</td></tr>)}</tbody></table>{!txs.length&&<div className="empty">No transactions yet.</div>}</div>{show&&<Modal title="Issue a book" close={()=>setShow(false)}><form className="form-grid" onSubmit={issue}><label>Book<select name="bookId" required>{books.filter(b=>b.availableCopies>0).map(b=><option value={b.id} key={b.id}>{b.title} ({b.availableCopies} available)</option>)}</select></label><label>Student<select name="studentId" required>{students.map(s=><option value={s.id} key={s.id}>{s.name} — {s.email}</option>)}</select></label><button className="btn btn-primary form-submit">Confirm issue · 14 days</button></form></Modal>}</>
}
function Auth({title,subtitle,onSubmit,mode}){return <div className="auth-wrap"><div className="auth-card"><div className="auth-mark"><Library/></div><h1>{title}</h1><p>{subtitle}</p><form onSubmit={onSubmit} className="form-grid">{mode==='register'&&<Field name="name" label="Full name" required/>}<Field name="email" label="Email address" type="email" required/><Field name="password" label="Password" type="password" required/><button className="btn btn-primary form-submit">{mode==='login'?'Sign in':'Create account'}</button></form><div className="auth-switch">{mode==='login'?<>New to the library? <Link to="/register">Create an account</Link></>:<>Already registered? <Link to="/login">Sign in</Link></>}</div></div></div>}
function Field({name,label,type='text',required,defaultValue}){return <label>{label}<input name={name} type={type} required={required} defaultValue={defaultValue??''} min={type==='number'?0:undefined}/></label>}
function Modal({title,close,children}){return <div className="modal-backdrop" onMouseDown={close}><div className="modal" onMouseDown={e=>e.stopPropagation()}><div className="modal-head"><h2>{title}</h2><button className="icon-btn" onClick={close}><X/></button></div>{children}</div></div>}
function Forbidden(){return <div className="empty">This page is available to library staff only.</div>}
export default App
