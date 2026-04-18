import { useState } from 'react'
import { useParams, Link } from 'react-router-dom'
import { useQuery, useMutation, useQueryClient } from '@tanstack/react-query'
import { useAuth } from '../context/AuthContext'
import apiClient from '../api/client'

/* ─── Main page ─────────────────────────────────────────────────────────── */
export default function GroupDetail() {
  const { groupId } = useParams()
  const { user } = useAuth()
  const queryClient = useQueryClient()
  const [tab, setTab] = useState('expenses')
  const [showAddExpense, setShowAddExpense] = useState(false)
  const [showAddMember, setShowAddMember] = useState(false)
  const [showSettle, setShowSettle] = useState(false)

  const { data: group, isLoading } = useQuery({
    queryKey: ['group', groupId],
    queryFn: () => apiClient.get(`/groups/${groupId}`).then(r => r.data),
  })

  const { data: expenses = [] } = useQuery({
    queryKey: ['expenses', groupId],
    queryFn: () => apiClient.get(`/expenses/group/${groupId}`).then(r => r.data.content ?? []),
  })

  const { data: balance } = useQuery({
    queryKey: ['balance', groupId],
    queryFn: () => apiClient.get(`/balances/group/${groupId}`).then(r => r.data),
  })

  const invalidate = keys => keys.forEach(k => queryClient.invalidateQueries([k, groupId]))

  if (isLoading) return <PageLoader />
  if (!group) return <div className="text-center py-20 text-slate-500">Group not found</div>

  const tabs = [
    { id: 'expenses', label: 'Expenses', count: expenses.length },
    { id: 'balances', label: 'Balances' },
    { id: 'members',  label: 'Members', count: group.members?.length },
  ]

  return (
    <div>
      {/* ── Header ── */}
      <div className="flex items-start justify-between mb-6 gap-4">
        <div className="flex items-center gap-3 min-w-0">
          <Link to="/dashboard" className="text-slate-400 hover:text-slate-600 flex-shrink-0">
            <svg className="w-5 h-5" fill="none" stroke="currentColor" viewBox="0 0 24 24">
              <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M15 19l-7-7 7-7" />
            </svg>
          </Link>
          <div className="min-w-0">
            <h1 className="page-title truncate">{group.name}</h1>
            {group.description && (
              <p className="page-subtitle truncate">{group.description}</p>
            )}
          </div>
        </div>

        <div className="flex items-center gap-2 flex-shrink-0">
          <button onClick={() => setShowAddMember(true)} className="btn-secondary">
            <svg className="w-4 h-4" fill="none" stroke="currentColor" viewBox="0 0 24 24">
              <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2}
                d="M18 9v3m0 0v3m0-3h3m-3 0h-3m-2-5a4 4 0 11-8 0 4 4 0 018 0zM3 20a6 6 0 0112 0v1H3v-1z" />
            </svg>
            Add member
          </button>
          <button onClick={() => setShowAddExpense(true)} className="btn-primary">
            <svg className="w-4 h-4" fill="none" stroke="currentColor" viewBox="0 0 24 24">
              <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M12 4v16m8-8H4" />
            </svg>
            Add expense
          </button>
        </div>
      </div>

      {/* ── Tabs ── */}
      <div className="tab-bar">
        {tabs.map(t => (
          <button
            key={t.id}
            onClick={() => setTab(t.id)}
            className={tab === t.id ? 'tab-btn-active' : 'tab-btn'}
          >
            {t.label}
            {t.count != null && (
              <span className={`ml-1.5 px-1.5 py-0.5 rounded text-xs font-medium ${
                tab === t.id ? 'bg-indigo-100 text-indigo-700' : 'bg-slate-100 text-slate-500'
              }`}>
                {t.count}
              </span>
            )}
          </button>
        ))}
      </div>

      {/* ── Tab content ── */}
      {tab === 'expenses' && (
        <ExpensesTab expenses={expenses} onAddClick={() => setShowAddExpense(true)} />
      )}
      {tab === 'balances' && balance && (
        <BalancesTab balance={balance} onSettleClick={() => setShowSettle(true)} />
      )}
      {tab === 'members' && (
        <MembersTab members={group.members} onAddClick={() => setShowAddMember(true)} />
      )}

      {/* ── Modals ── */}
      {showAddExpense && (
        <AddExpenseModal
          groupId={groupId}
          members={group.members}
          currentUserId={user.userId}
          onClose={() => setShowAddExpense(false)}
          onSuccess={() => { invalidate(['expenses', 'balance']); setShowAddExpense(false) }}
        />
      )}
      {showAddMember && (
        <AddMemberModal
          groupId={groupId}
          onClose={() => setShowAddMember(false)}
          onSuccess={() => { invalidate(['group']); setShowAddMember(false) }}
        />
      )}
      {showSettle && (
        <SettleModal
          groupId={groupId}
          members={group.members}
          onClose={() => setShowSettle(false)}
          onSuccess={() => { invalidate(['balance']); setShowSettle(false) }}
        />
      )}
    </div>
  )
}

/* ─── Expenses tab ──────────────────────────────────────────────────────── */
function ExpensesTab({ expenses, onAddClick }) {
  if (expenses.length === 0) {
    return (
      <div className="flex flex-col items-center justify-center py-16 text-center">
        <div className="w-14 h-14 bg-slate-100 rounded-2xl flex items-center justify-center mb-4">
          <svg className="w-7 h-7 text-slate-400" fill="none" stroke="currentColor" viewBox="0 0 24 24">
            <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={1.5}
              d="M9 5H7a2 2 0 00-2 2v12a2 2 0 002 2h10a2 2 0 002-2V7a2 2 0 00-2-2h-2M9 5a2 2 0 002 2h2a2 2 0 002-2M9 5a2 2 0 012-2h2a2 2 0 012 2" />
          </svg>
        </div>
        <p className="text-sm font-medium text-slate-900 mb-1">No expenses yet</p>
        <p className="text-sm text-slate-500 mb-4">Add the first expense to get started.</p>
        <button onClick={onAddClick} className="btn-primary">Add expense</button>
      </div>
    )
  }

  return (
    <div className="space-y-2">
      {expenses.map(expense => (
        <div key={expense.id} className="card flex items-center gap-4">
          <div className="w-10 h-10 bg-indigo-50 rounded-xl flex items-center justify-center flex-shrink-0">
            <span className="text-lg">{categoryEmoji(expense.category)}</span>
          </div>

          <div className="flex-1 min-w-0">
            <p className="text-sm font-semibold text-slate-900 truncate">{expense.description}</p>
            <p className="text-xs text-slate-500 mt-0.5">
              Paid by <span className="font-medium text-slate-700">{expense.paidByName}</span>
              {' · '}
              {new Date(expense.expenseDate).toLocaleDateString('en-US', { month: 'short', day: 'numeric' })}
              {expense.category && <> · <span className="capitalize">{expense.category}</span></>}
            </p>
          </div>

          <div className="text-right flex-shrink-0">
            <p className="text-base font-bold text-slate-900">${Number(expense.amount).toFixed(2)}</p>
            <span className="badge-gray text-xs">{expense.splitType}</span>
          </div>
        </div>
      ))}
    </div>
  )
}

function categoryEmoji(cat) {
  const map = { food: '🍽️', transport: '🚗', rent: '🏠', utilities: '💡', entertainment: '🎬', travel: '✈️', shopping: '🛍️' }
  return map[(cat || '').toLowerCase()] ?? '💰'
}

/* ─── Balances tab ──────────────────────────────────────────────────────── */
function BalancesTab({ balance, onSettleClick }) {
  return (
    <div className="grid grid-cols-1 lg:grid-cols-2 gap-6">
      {/* Net balances */}
      <div className="card">
        <div className="flex items-center justify-between mb-4">
          <h3 className="text-sm font-semibold text-slate-900">Net balances</h3>
        </div>
        <div className="space-y-3">
          {balance.userBalances?.map(u => {
            const net = Number(u.netBalance)
            const isPos = net > 0
            const isNeg = net < 0
            return (
              <div key={u.userId} className="flex items-center gap-3">
                <div className="avatar w-8 h-8 bg-slate-200 text-slate-600 text-xs flex-shrink-0">
                  {(u.userName || '?').charAt(0).toUpperCase()}
                </div>
                <div className="flex-1 min-w-0">
                  <p className="text-sm font-medium text-slate-900 truncate">{u.userName}</p>
                  <p className="text-xs text-slate-500">
                    paid ${Number(u.totalPaid).toFixed(2)} · owed ${Number(u.totalOwed).toFixed(2)}
                  </p>
                </div>
                <span className={`text-sm font-bold ${isPos ? 'text-emerald-600' : isNeg ? 'text-red-500' : 'text-slate-400'}`}>
                  {isPos ? '+' : ''}{net.toFixed(2)}
                </span>
              </div>
            )
          })}
        </div>
      </div>

      {/* Suggested settlements */}
      <div className="card">
        <div className="flex items-center justify-between mb-4">
          <h3 className="text-sm font-semibold text-slate-900">Suggested settlements</h3>
          <button onClick={onSettleClick} className="btn-secondary text-xs px-3 py-1.5">
            Record payment
          </button>
        </div>

        {balance.simplifiedDebts?.length === 0 ? (
          <div className="flex flex-col items-center py-8 text-center">
            <span className="text-3xl mb-2">🎉</span>
            <p className="text-sm font-medium text-slate-900">All settled up!</p>
            <p className="text-xs text-slate-500 mt-1">No outstanding balances.</p>
          </div>
        ) : (
          <div className="space-y-3">
            {balance.simplifiedDebts?.map((d, i) => (
              <div key={i} className="flex items-center gap-3 p-3 bg-slate-50 rounded-lg">
                <div className="avatar w-7 h-7 bg-red-100 text-red-600 text-xs flex-shrink-0">
                  {d.fromUserName.charAt(0).toUpperCase()}
                </div>
                <div className="flex-1 min-w-0 text-sm">
                  <span className="font-medium text-slate-900">{d.fromUserName}</span>
                  <span className="text-slate-500"> owes </span>
                  <span className="font-medium text-slate-900">{d.toUserName}</span>
                </div>
                <span className="text-sm font-bold text-slate-900 flex-shrink-0">
                  ${Number(d.amount).toFixed(2)}
                </span>
              </div>
            ))}
          </div>
        )}
      </div>
    </div>
  )
}

/* ─── Members tab ───────────────────────────────────────────────────────── */
function MembersTab({ members, onAddClick }) {
  return (
    <div className="card max-w-lg">
      <div className="flex items-center justify-between mb-4">
        <h3 className="text-sm font-semibold text-slate-900">
          {members?.length ?? 0} member{members?.length !== 1 ? 's' : ''}
        </h3>
        <button onClick={onAddClick} className="btn-secondary text-xs px-3 py-1.5">
          <svg className="w-3.5 h-3.5" fill="none" stroke="currentColor" viewBox="0 0 24 24">
            <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M12 4v16m8-8H4" />
          </svg>
          Add
        </button>
      </div>
      <div className="divide-y divide-slate-100">
        {members?.map(m => (
          <div key={m.userId} className="flex items-center gap-3 py-3">
            <div className="avatar w-9 h-9 bg-indigo-100 text-indigo-700 text-sm flex-shrink-0">
              {(m.fullName || m.username || '?').charAt(0).toUpperCase()}
            </div>
            <div className="flex-1 min-w-0">
              <p className="text-sm font-medium text-slate-900 truncate">
                {m.fullName || m.username}
              </p>
              <p className="text-xs text-slate-500">@{m.username}</p>
            </div>
            <span className={m.role === 'ADMIN' ? 'badge-blue' : 'badge-gray'}>
              {m.role}
            </span>
          </div>
        ))}
      </div>
    </div>
  )
}

/* ─── Add Expense Modal ─────────────────────────────────────────────────── */
function AddExpenseModal({ groupId, members, currentUserId, onClose, onSuccess }) {
  const [form, setForm] = useState({
    description: '', amount: '', splitType: 'EQUAL', category: '', notes: ''
  })
  const [selected, setSelected] = useState(members?.map(m => m.userId) ?? [])
  const [error, setError] = useState('')

  const mutation = useMutation({
    mutationFn: data => apiClient.post('/expenses', data),
    onSuccess,
    onError: err => setError(err.response?.data?.message || 'Failed to create expense'),
  })

  const toggle = id => setSelected(prev =>
    prev.includes(id) ? prev.filter(x => x !== id) : [...prev, id]
  )

  const handleSubmit = e => {
    e.preventDefault()
    setError('')
    if (selected.length === 0) { setError('Select at least one participant'); return }
    mutation.mutate({
      groupId: parseInt(groupId),
      description: form.description,
      amount: parseFloat(form.amount),
      paidById: currentUserId,
      splitType: form.splitType,
      splits: selected.map(userId => ({ userId })),
      category: form.category || null,
      notes: form.notes || null,
    })
  }

  return (
    <Modal title="Add expense" onClose={onClose}>
      {error && <ErrorAlert msg={error} />}
      <form onSubmit={handleSubmit} className="space-y-4">
        <div>
          <label className="input-label">Description *</label>
          <input className="input-field" placeholder="e.g. Dinner, Groceries"
            value={form.description} onChange={e => setForm({ ...form, description: e.target.value })} required />
        </div>

        <div className="grid grid-cols-2 gap-3">
          <div>
            <label className="input-label">Amount *</label>
            <div className="relative">
              <span className="absolute left-3 top-1/2 -translate-y-1/2 text-slate-400 text-sm">$</span>
              <input className="input-field pl-7" type="number" step="0.01" min="0.01"
                placeholder="0.00" value={form.amount}
                onChange={e => setForm({ ...form, amount: e.target.value })} required />
            </div>
          </div>
          <div>
            <label className="input-label">Split type</label>
            <select className="input-field" value={form.splitType}
              onChange={e => setForm({ ...form, splitType: e.target.value })}>
              <option value="EQUAL">Equal</option>
              <option value="EXACT">Exact</option>
              <option value="PERCENTAGE">Percentage</option>
            </select>
          </div>
        </div>

        <div>
          <label className="input-label">Category</label>
          <input className="input-field" placeholder="Food, Transport, Rent…"
            value={form.category} onChange={e => setForm({ ...form, category: e.target.value })} />
        </div>

        <div>
          <label className="input-label">Split with *</label>
          <div className="border border-slate-200 rounded-lg divide-y divide-slate-100 max-h-44 overflow-y-auto">
            {members?.map(m => (
              <label key={m.userId}
                className="flex items-center gap-3 px-3 py-2.5 hover:bg-slate-50 cursor-pointer">
                <input type="checkbox" className="w-4 h-4 accent-indigo-600 flex-shrink-0"
                  checked={selected.includes(m.userId)} onChange={() => toggle(m.userId)} />
                <div className="avatar w-7 h-7 bg-indigo-100 text-indigo-700 text-xs flex-shrink-0">
                  {(m.fullName || m.username).charAt(0).toUpperCase()}
                </div>
                <span className="text-sm text-slate-900">{m.fullName || m.username}</span>
              </label>
            ))}
          </div>
        </div>

        <div>
          <label className="input-label">Notes</label>
          <textarea className="input-field resize-none" rows={2} placeholder="Optional"
            value={form.notes} onChange={e => setForm({ ...form, notes: e.target.value })} />
        </div>

        <ModalActions onCancel={onClose} loading={mutation.isPending} label="Add expense" />
      </form>
    </Modal>
  )
}

/* ─── Add Member Modal ──────────────────────────────────────────────────── */
function AddMemberModal({ groupId, onClose, onSuccess }) {
  const [query, setQuery] = useState('')
  const [results, setResults] = useState([])
  const [selected, setSelected] = useState(null)
  const [searching, setSearching] = useState(false)
  const [error, setError] = useState('')

  const mutation = useMutation({
    mutationFn: data => apiClient.post(`/groups/${groupId}/members`, data),
    onSuccess,
    onError: err => setError(err.response?.data?.message || 'Failed to add member'),
  })

  const search = async val => {
    setQuery(val)
    setSelected(null)
    setError('')
    if (val.length < 2) { setResults([]); return }
    setSearching(true)
    try {
      const res = await apiClient.get(`/users/search?query=${encodeURIComponent(val)}`)
      setResults(res.data)
    } finally {
      setSearching(false)
    }
  }

  const pick = u => { setSelected(u); setQuery(u.fullName || u.username); setResults([]) }

  const handleSubmit = e => {
    e.preventDefault()
    if (!selected) { setError('Select a user from the list'); return }
    mutation.mutate({ userId: selected.userId, role: 'MEMBER' })
  }

  return (
    <Modal title="Add member" onClose={onClose}>
      {error && <ErrorAlert msg={error} />}
      <form onSubmit={handleSubmit} className="space-y-4">
        <div className="relative">
          <label className="input-label">Search by name, username, or email</label>
          <div className="relative">
            <svg className="absolute left-3 top-1/2 -translate-y-1/2 w-4 h-4 text-slate-400"
              fill="none" stroke="currentColor" viewBox="0 0 24 24">
              <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2}
                d="M21 21l-6-6m2-5a7 7 0 11-14 0 7 7 0 0114 0z" />
            </svg>
            <input className="input-field pl-9 pr-9" placeholder="Start typing…"
              value={query} onChange={e => search(e.target.value)} autoComplete="off" />
            {searching && (
              <svg className="absolute right-3 top-1/2 -translate-y-1/2 animate-spin w-4 h-4 text-indigo-500"
                fill="none" viewBox="0 0 24 24">
                <circle className="opacity-25" cx="12" cy="12" r="10" stroke="currentColor" strokeWidth="4" />
                <path className="opacity-75" fill="currentColor" d="M4 12a8 8 0 018-8v8H4z" />
              </svg>
            )}
          </div>

          {results.length > 0 && (
            <div className="absolute z-10 w-full mt-1 bg-white border border-slate-200 rounded-lg shadow-lg overflow-hidden">
              {results.map(u => (
                <button key={u.userId} type="button" onClick={() => pick(u)}
                  className="w-full flex items-center gap-3 px-4 py-3 hover:bg-indigo-50 text-left border-b border-slate-100 last:border-0 transition-colors">
                  <div className="avatar w-8 h-8 bg-indigo-100 text-indigo-700 text-sm flex-shrink-0">
                    {(u.fullName || u.username).charAt(0).toUpperCase()}
                  </div>
                  <div className="min-w-0">
                    <p className="text-sm font-medium text-slate-900 truncate">{u.fullName || u.username}</p>
                    <p className="text-xs text-slate-500 truncate">@{u.username} · {u.email}</p>
                  </div>
                </button>
              ))}
            </div>
          )}

          {query.length >= 2 && results.length === 0 && !searching && (
            <div className="absolute z-10 w-full mt-1 bg-white border border-slate-200 rounded-lg shadow-lg px-4 py-3 text-sm text-slate-500">
              No users found for "{query}"
            </div>
          )}
        </div>

        {selected && (
          <div className="flex items-center gap-3 p-3 bg-indigo-50 border border-indigo-200 rounded-lg">
            <div className="avatar w-9 h-9 bg-indigo-600 text-sm flex-shrink-0">
              {(selected.fullName || selected.username).charAt(0).toUpperCase()}
            </div>
            <div className="min-w-0">
              <p className="text-sm font-semibold text-slate-900">{selected.fullName || selected.username}</p>
              <p className="text-xs text-slate-500">@{selected.username}</p>
            </div>
            <button type="button" onClick={() => { setSelected(null); setQuery('') }}
              className="ml-auto text-slate-400 hover:text-slate-600">
              <svg className="w-4 h-4" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M6 18L18 6M6 6l12 12" />
              </svg>
            </button>
          </div>
        )}

        <ModalActions onCancel={onClose} loading={mutation.isPending}
          label="Add member" disabled={!selected} />
      </form>
    </Modal>
  )
}

/* ─── Settle Modal ──────────────────────────────────────────────────────── */
function SettleModal({ groupId, members, onClose, onSuccess }) {
  const [form, setForm] = useState({ payerId: '', payeeId: '', amount: '', notes: '' })
  const [error, setError] = useState('')

  const mutation = useMutation({
    mutationFn: data => apiClient.post('/settlements', data),
    onSuccess,
    onError: err => setError(err.response?.data?.message || 'Failed to record settlement'),
  })

  const handleSubmit = e => {
    e.preventDefault()
    if (form.payerId === form.payeeId) { setError('Payer and payee must be different'); return }
    mutation.mutate({
      groupId: parseInt(groupId),
      payerId: parseInt(form.payerId),
      payeeId: parseInt(form.payeeId),
      amount: parseFloat(form.amount),
      notes: form.notes || null,
    })
  }

  const memberOptions = members?.map(m => (
    <option key={m.userId} value={m.userId}>{m.fullName || m.username}</option>
  ))

  return (
    <Modal title="Record payment" onClose={onClose}>
      {error && <ErrorAlert msg={error} />}
      <form onSubmit={handleSubmit} className="space-y-4">
        <div>
          <label className="input-label">Who paid?</label>
          <select className="input-field" value={form.payerId}
            onChange={e => setForm({ ...form, payerId: e.target.value })} required>
            <option value="">Select person</option>
            {memberOptions}
          </select>
        </div>
        <div>
          <label className="input-label">Paid to</label>
          <select className="input-field" value={form.payeeId}
            onChange={e => setForm({ ...form, payeeId: e.target.value })} required>
            <option value="">Select person</option>
            {memberOptions}
          </select>
        </div>
        <div>
          <label className="input-label">Amount</label>
          <div className="relative">
            <span className="absolute left-3 top-1/2 -translate-y-1/2 text-slate-400 text-sm">$</span>
            <input className="input-field pl-7" type="number" step="0.01" min="0.01"
              placeholder="0.00" value={form.amount}
              onChange={e => setForm({ ...form, amount: e.target.value })} required />
          </div>
        </div>
        <div>
          <label className="input-label">Notes</label>
          <input className="input-field" placeholder="e.g. Bank transfer, Cash"
            value={form.notes} onChange={e => setForm({ ...form, notes: e.target.value })} />
        </div>
        <ModalActions onCancel={onClose} loading={mutation.isPending} label="Record payment" />
      </form>
    </Modal>
  )
}

/* ─── Shared UI helpers ─────────────────────────────────────────────────── */
function Modal({ title, onClose, children }) {
  return (
    <div className="fixed inset-0 z-50 flex items-center justify-center p-4">
      <div className="absolute inset-0 bg-black/40 backdrop-blur-sm" onClick={onClose} />
      <div className="relative bg-white rounded-2xl shadow-2xl w-full max-w-md max-h-[90vh] overflow-y-auto">
        <div className="flex items-center justify-between px-6 py-4 border-b border-slate-100">
          <h2 className="text-base font-semibold text-slate-900">{title}</h2>
          <button onClick={onClose}
            className="w-8 h-8 flex items-center justify-center rounded-lg text-slate-400 hover:text-slate-600 hover:bg-slate-100 transition-colors">
            <svg className="w-4 h-4" fill="none" stroke="currentColor" viewBox="0 0 24 24">
              <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M6 18L18 6M6 6l12 12" />
            </svg>
          </button>
        </div>
        <div className="px-6 py-5">{children}</div>
      </div>
    </div>
  )
}

function ModalActions({ onCancel, loading, label, disabled = false }) {
  return (
    <div className="flex gap-2 pt-2">
      <button type="submit" className="btn-primary flex-1" disabled={loading || disabled}>
        {loading
          ? <><svg className="animate-spin w-4 h-4" fill="none" viewBox="0 0 24 24">
              <circle className="opacity-25" cx="12" cy="12" r="10" stroke="currentColor" strokeWidth="4" />
              <path className="opacity-75" fill="currentColor" d="M4 12a8 8 0 018-8v8H4z" />
            </svg> Saving…</>
          : label
        }
      </button>
      <button type="button" onClick={onCancel} className="btn-secondary flex-1">Cancel</button>
    </div>
  )
}

function ErrorAlert({ msg }) {
  return (
    <div className="alert-error mb-4">
      <svg className="w-4 h-4 flex-shrink-0 mt-0.5" fill="currentColor" viewBox="0 0 20 20">
        <path fillRule="evenodd" d="M10 18a8 8 0 100-16 8 8 0 000 16zM8.707 7.293a1 1 0 00-1.414 1.414L8.586 10l-1.293 1.293a1 1 0 101.414 1.414L10 11.414l1.293 1.293a1 1 0 001.414-1.414L11.414 10l1.293-1.293a1 1 0 00-1.414-1.414L10 8.586 8.707 7.293z" clipRule="evenodd" />
      </svg>
      {msg}
    </div>
  )
}

function PageLoader() {
  return (
    <div className="flex items-center justify-center py-20">
      <svg className="animate-spin w-6 h-6 text-indigo-500" fill="none" viewBox="0 0 24 24">
        <circle className="opacity-25" cx="12" cy="12" r="10" stroke="currentColor" strokeWidth="4" />
        <path className="opacity-75" fill="currentColor" d="M4 12a8 8 0 018-8v8H4z" />
      </svg>
    </div>
  )
}
