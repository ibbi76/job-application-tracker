import { useState, useEffect } from "react";
import type { Job } from "../types/job";
import { addJob, deleteJob, getJobs, updateJob } from '../services/jobService';
import JobRow from "./JobRow";
function JobTable(){

  const [jobs, setJobs] = useState<Job[]>([]);
  const [searchText, setSearchText] = useState("");
  const headerClasses: string = "px-4 py-3 whitespace-nowrap";
  
  async function handleDeleteButton(id: number){
    
    await deleteJob(id);

    setJobs(jobs.filter(job => job.id !== id));

  }

  function handleJobChange<K extends keyof Job>(
    id: number,
    field: K,
    value: Job[K]
  ) {
    const newJobs = jobs.map(job => {
      if(job.id === id){
        return {
          ...job,
          [field]: value
        };
      }

      return job;
    });
    
    setJobs(newJobs);
  }

  async function handleAddButton() {

    const newJob = {
      jobAndCompany: "",
      locationType: "",
      applicationStatus: "",
      decisionStatus: "",
      dateApplied: "",
      followUpDate: "",
      jobLink: "",
      notes: ""
    };

    const job = await addJob(newJob);

    setJobs([job, ...jobs]);
  };

  async function handleJobUpdate(job: Job) {
    await updateJob(job);
  }

  async function handleJobChangeAndSave<K extends keyof Job>(id: number, field: K, value: Job[K]){
    let updatedJob: Job | undefined;

    const newJobs = jobs.map(job => {
      if(job.id === id){
        updatedJob = {...job, [field]: value}

        return updatedJob;
      }
      
      return job;
    })

    setJobs(newJobs);

    if(updatedJob) {
      await updateJob(updatedJob);
    }
  }

  useEffect(() => {
    async function loadJobs(){
      const data = await getJobs();
      setJobs(data);
    }
  
    loadJobs();
  }, []);

  const visibleJobs = [...jobs]
  .filter((job) => {
    const query = searchText.trim().toLowerCase();
    if(query === "") {
      return true;
    }
    return job.jobAndCompany.toLowerCase().includes(query);
  })
  .sort((a, b) => {
    const aDeclined = a.decisionStatus === "decline" ? 1 : 0;
    const bDeclined = b.decisionStatus === "decline" ? 1 : 0;

    const aScreening = a.applicationStatus === "screening" ? 0 : 1;
    const bScreening = b.applicationStatus === "screening" ? 0 : 1;

    return (aDeclined - bDeclined) || (aScreening - bScreening);
  });

  return (
    <section className="rounded-xl border border-slate-200 bg-white shadow-sm dark:border-slate-800 dark:bg-slate-900">
      <div className="flex items-center justify-between gap-4 border-b border-slate-200 px-5 py-4 dark:border-slate-800">
        <p className="text-sm text-slate-600 dark:text-slate-400">
          <span className="font-semibold text-slate-900 dark:text-slate-100">{visibleJobs.length}</span> {visibleJobs.length === 1 ? "application" : "applications"}
        </p>

        <input 
        type="text"
        placeholder="Search job or company..."
        value={searchText}
        onChange={(event) => setSearchText(event.target.value)}
        className="rounded-lg border border-slate-200 bg-white px-4 py-2 text-sm text-slate-800 shadow-sm placeholder:text-slate-400 focus:border-indigo-400 focus:outline-none focus:ring-2 focus:ring-indigo-100 dark:border-slate-700 dark:bg-slate-950 dark:text-slate-200"
        />
        
        <button
          onClick={() => handleAddButton()}
          className="cursor-pointer rounded-lg bg-indigo-600 px-4 py-2 text-sm font-medium text-white shadow-sm hover:bg-indigo-500 focus-visible:outline-2 focus-visible:outline-offset-2 focus-visible:outline-indigo-600"
        >
          + Add application
        </button>
      </div>

      <div className="overflow-x-auto">
        <table className="w-full text-left text-sm">
          <thead className="bg-slate-50 text-xs font-semibold uppercase tracking-wide text-slate-500 dark:bg-slate-800/50 dark:text-slate-400">
            <tr>
              <th className={headerClasses}>Job & Company</th>
              <th className={headerClasses}>Location Type</th>
              <th className={headerClasses}>Application Status</th>
              <th className={headerClasses}>Decision Status</th>
              <th className={headerClasses}>Date applied</th>
              <th className={headerClasses}>Follow-Up Date</th>
              <th className={headerClasses}>Job Link</th>
              <th className={headerClasses}>Notes</th>
              <th className={headerClasses}><span className="sr-only">Delete</span></th>
            </tr>
          </thead>
          <tbody className="divide-y divide-slate-100 dark:divide-slate-800">
            {visibleJobs.map((row) => (
              <JobRow 
              key={row.id}
              row={row}
              handleDeleteButton={handleDeleteButton}
              handleJobChange={handleJobChange}
              handleJobUpdate={handleJobUpdate}
              handleJobChangeAndSave={handleJobChangeAndSave} />
            ))}
          </tbody>
        </table>
      </div>

      {jobs.length === 0 && (
        <p className="px-5 py-12 text-center text-sm text-slate-500 dark:text-slate-400">
          No applications yet. Click "Add application" to start tracking.
        </p>
      )}
    </section>
  );
}

export default JobTable;