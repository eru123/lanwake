export function NotFound() {
  return (
    <div className="wrap nf">
      <span className="lab">Error 404</span>
      <h1>This page is <i>asleep.</i></h1>
      <p>No packet can wake it, because it does not exist. Check the address, or go back to the start.</p>
      <p><a className="ul" href="/">Go to the home page</a></p>
    </div>
  );
}
