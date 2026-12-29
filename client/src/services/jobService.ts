import type { Job } from "../types/job";

const API_BASE = "/api/jobs";

export async function getJobs(){
  const response = await fetch(`${API_BASE}`);

  return response.json();
}

export async function addJob(job: Omit<Job, "id">){
  const response = await fetch(`${API_BASE}`, {
    method: 'POST',
    headers: {
      "Content-Type": "application/json"
    },
    body: JSON.stringify(job)
  });

  return response.json();
}

export async function deleteJob(id: number){
  await fetch(`${API_BASE}/${id}`, {
    method: 'DELETE'
  });
}

export async function updateJob(job: Job){
  const response = await fetch(`${API_BASE}`, {
    method: 'PUT',
    headers: {
      "Content-Type": "application/json"
    },
    body: JSON.stringify(job)
  });

  return response.json();
}