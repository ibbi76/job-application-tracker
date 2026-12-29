import type { Option } from "../types/job"

export const LOCATION_OPTIONS: Option[] = [
  { value: 'remote', label: 'Remote' },
  { value: 'hybrid', label: 'Hybrid' },
  { value: 'site', label: 'On-site' },
]

export const APPLICATION_STATUS_OPTIONS: Option[] = [
  { value: 'draft', label: 'Draft' },
  { value: 'applied', label: 'Applied' },
  { value: 'screening', label: 'Screening' },
  { value: 'interview', label: 'Interviewing' },
  { value: 'negotiate', label: 'Negotiating' },
  { value: 'inactive', label: 'Inactive' },
]
export const DECISION_STATUS_OPTIONS: Option[] = [
  { value: 'pending', label: 'Pending' },
  { value: 'offer', label: 'Offered' },
  { value: 'accepted', label: 'Accepted' },
  { value: 'decline', label: 'Declined' },
  { value: 'ghost', label: 'Ghosted' },
  { value: 'withdraw', label: 'Withdrawn' },
  { value: 'hold', label: 'On hold' },
]

export const EMPTY_STATUS_STYLE = 'bg-transparent text-slate-500 ring-slate-200 dark:text-slate-400 dark:ring-slate-700'

export const STATUS_STYLES: Record<string, string> = {
  draft: 'bg-slate-100 text-slate-700 ring-slate-200 dark:bg-slate-800 dark:text-slate-300 dark:ring-slate-700',
  applied: 'bg-sky-50 text-sky-800 ring-sky-200 dark:bg-sky-950/60 dark:text-sky-200 dark:ring-sky-800',
  screening: 'bg-indigo-50 text-indigo-800 ring-indigo-200 dark:bg-indigo-950/60 dark:text-indigo-200 dark:ring-indigo-800',
  interview: 'bg-violet-50 text-violet-800 ring-violet-200 dark:bg-violet-950/60 dark:text-violet-200 dark:ring-violet-800',
  negotiate: 'bg-teal-50 text-teal-800 ring-teal-200 dark:bg-teal-950/60 dark:text-teal-200 dark:ring-teal-800',
  inactive: 'bg-zinc-100 text-zinc-600 ring-zinc-200 dark:bg-zinc-800 dark:text-zinc-400 dark:ring-zinc-700',
  pending: 'bg-amber-50 text-amber-800 ring-amber-200 dark:bg-amber-950/60 dark:text-amber-200 dark:ring-amber-800',
  offer: 'bg-emerald-50 text-emerald-800 ring-emerald-200 dark:bg-emerald-950/60 dark:text-emerald-200 dark:ring-emerald-800',
  accepted: 'bg-green-100 text-green-800 ring-green-300 dark:bg-green-950/60 dark:text-green-200 dark:ring-green-700',
  decline: 'bg-rose-50 text-rose-800 ring-rose-200 dark:bg-rose-950/60 dark:text-rose-200 dark:ring-rose-800',
  ghost: 'bg-zinc-100 text-zinc-600 ring-zinc-200 dark:bg-zinc-800 dark:text-zinc-400 dark:ring-zinc-700',
  withdraw: 'bg-orange-50 text-orange-800 ring-orange-200 dark:bg-orange-950/60 dark:text-orange-200 dark:ring-orange-800',
  hold: 'bg-stone-100 text-stone-700 ring-stone-200 dark:bg-stone-800 dark:text-stone-300 dark:ring-stone-700',
}