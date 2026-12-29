export type Option = {
  value: string;
  label: string;
};

export interface Job {
  id: number;
  jobAndCompany: string;
  locationType: string;
  applicationStatus: string;
  decisionStatus: string;
  dateApplied: string;
  followUpDate: string;
  jobLink: string;
  notes: string;
};

export interface JobRowProps {
  row: Job;
  handleDeleteButton: (id: number) => void;
  handleJobChange: (id: number, field: keyof Job, value: string) => void;
  handleJobUpdate: (job: Job) => void;
  handleJobChangeAndSave: (id: number, field: keyof Job, value: string) => void;
};

export interface JobSearchProps {
  text: string;
  handleTextChange: () => void;
}