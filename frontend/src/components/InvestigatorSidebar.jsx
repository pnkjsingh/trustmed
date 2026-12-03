import { Link, useLocation } from 'react-router-dom';
import '../style/OperationsSidebar.css'; // Reuse same styling

const InvestigatorSidebar = () => {
  const location = useLocation();

  const isActive = (path) => location.pathname.endsWith(path);

  return (
    <div className="sidebar">
      <center><h2>Investigator Panel</h2></center>
      <ul>
        <li className={isActive('my-account') ? 'active' : ''}>
          <Link to="/investigator/my-account">My Account</Link>
        </li>
        <li className={isActive('my-cases') ? 'active' : ''}>
          <Link to="/investigator/my-cases">Assigned Cases</Link>
        </li>
      </ul>
    </div>
  );
};

export default InvestigatorSidebar;