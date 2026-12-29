import JobTable from './components/JobTable';

function App() {


  return (
    <main className="mx-auto max-w-screen-2xl px-6 py-10">
      <header className="mb-8">
        <h1 className="text-3xl font-semibold tracking-tight text-slate-900 dark:text-slate-100">Job Applications</h1>
        <p className="mt-2 text-base text-slate-600 dark:text-slate-400">Track and organise all your job applications in one place.</p>
      </header>
      <JobTable />
    </main>
  )
}

export default App
