import type { JobRowProps } from "../types/job";

import { LOCATION_OPTIONS, APPLICATION_STATUS_OPTIONS, DECISION_STATUS_OPTIONS, STATUS_STYLES, EMPTY_STATUS_STYLE } from "../constants/jobOptions";

const cellClasses = "px-2 py-2 align-middle";
const inputClasses = "w-full rounded-md border border-transparent bg-transparent px-2 py-1.5 text-slate-800 placeholder:text-slate-400 hover:border-slate-200 focus:border-indigo-400 focus:bg-white focus:outline-none focus:ring-2 focus:ring-indigo-100 dark:text-slate-200 dark:placeholder:text-slate-500 dark:hover:border-slate-700 dark:focus:border-indigo-500 dark:focus:bg-slate-950 dark:focus:ring-indigo-900";
const statusBaseClasses = "w-full cursor-pointer rounded-md px-2 py-1.5 font-medium ring-1 ring-inset focus:outline-none focus:ring-2 focus:ring-indigo-400";

function statusClasses(value: string) {
  return `${statusBaseClasses} ${STATUS_STYLES[value] ?? EMPTY_STATUS_STYLE}`;
}

function JobRow({ row, handleDeleteButton, handleJobChange, handleJobUpdate, handleJobChangeAndSave }: JobRowProps) {

  return(
    <tr className="hover:bg-slate-50/70 dark:hover:bg-slate-800/40">
      <td className={`${cellClasses} min-w-56`}><input type="text" className={`${inputClasses} font-medium`} placeholder="Role at Company" value={row.jobAndCompany} onChange={event => handleJobChange(row.id, "jobAndCompany", event.target.value)} onBlur={() => handleJobUpdate(row)}/></td>
      <td className={`${cellClasses} min-w-32`}>
        <select className={`${inputClasses} cursor-pointer`} value={row.locationType} onChange={event => handleJobChangeAndSave(row.id, "locationType", event.target.value)}>
          <option value="">--</option>
          {LOCATION_OPTIONS.map(option => (
            <option key={option.value} value={option.value}>{option.label}</option>
          ))}
        </select>
      </td>
      <td className={`${cellClasses} min-w-36`}>
        <select className={statusClasses(row.applicationStatus)} value={row.applicationStatus} onChange={event => handleJobChangeAndSave(row.id, "applicationStatus", event.target.value)}>
          <option value="">--</option>
          {APPLICATION_STATUS_OPTIONS.map(option => (
            <option key={option.value} value={option.value}>{option.label}</option>
          ))}
        </select>
      </td>
      <td className={`${cellClasses} min-w-36`}>
        <select className={statusClasses(row.decisionStatus)} value={row.decisionStatus} onChange={event => handleJobChangeAndSave(row.id, "decisionStatus", event.target.value)}>
          <option value="">--</option>
          {DECISION_STATUS_OPTIONS.map(option => (
            <option key={option.value} value={option.value}>{option.label}</option>
          ))}
        </select>
      </td>
      <td className={`${cellClasses} min-w-36`}><input type="date" className={inputClasses} value={row.dateApplied} onChange={event => handleJobChangeAndSave(row.id, "dateApplied", event.target.value)} /></td>
      <td className={`${cellClasses} min-w-36`}><input type="date" className={inputClasses} value={row.followUpDate} onChange={event => handleJobChangeAndSave(row.id, "followUpDate", event.target.value)} /></td>
      <td className={`${cellClasses} min-w-48`}>
        <input type="text" className={inputClasses} placeholder="https://..." value={row.jobLink} onChange={event => handleJobChange(row.id, "jobLink", event.target.value)} onBlur={() => handleJobUpdate(row)}/>
      </td>
      <td className={`${cellClasses} min-w-64`}>
        <input type="text" className={inputClasses} placeholder="Add a note..." value={row.notes} onChange={event => handleJobChange(row.id, "notes", event.target.value)} onBlur={() => handleJobUpdate(row)}/>
      </td>
      <td className={`${cellClasses} text-right`}>
        <button
          className="cursor-pointer rounded-md px-2 py-1 text-slate-400 hover:bg-rose-50 hover:text-rose-600 focus:outline-none focus-visible:ring-2 focus-visible:ring-rose-300 dark:hover:bg-rose-950 dark:hover:text-rose-400"
          aria-label="Delete application"
          title="Delete application"
          onClick={() => handleDeleteButton(row.id)}
        >
          ✕
        </button>
      </td>
    </tr>
  );
}

export default JobRow;
