import { BrowserRouter as Router, Routes, Route } from "react-router-dom";
import Navbar from "./components/Navbar";
import Home from "./pages/Home";
import Services from "./pages/Services";
import AboutUs from "./pages/AboutUs";
import ContactUs from "./pages/ContactUs";
import Login from "./pages/Login";
import AdminDashboard from "./pages/AdminDashboard";
import ManagerDashboard from "./pages/ManagerDashboard";
import OperationsDashboard from './pages/OperationsDashboard';
import NotFound from "./pages/NotFound";

import AllActiveAccounts from './components/AllActiveAccounts';
import AllInactiveAccounts from './components/AllInactiveAccounts';
import AllAccounts from './components/AllAccounts';
import UserDetails from './components/UserDetails';
import UpdateUserForm from './components/UpdateUserForm';

import CreateAccount from './components/CreateAccount';
import CreateClaimCase from './components/CreateClaimCase'; 
import AddCompany from './components/AddCompany';
import AllClaimCases from './components/AllClaimCases';// Import
import AllCompanyDetails from './components/AllCompanyDetails';
import ClaimDetailsPage from './components/ClaimDetailsPage';
import InsuredQuestionnaire from './components/InsuredQuestionnaire';
import FamilyDoctorForm from './components/FamilyDoctorForm';
import TreatingDoctorForm from './components/TreatingDoctorForm';

import ViewCompanyDetails from './components/ViewCompanyDetails';

import AllClaimsReport from './pages/reports/AllClaimsReport';
import ClaimsByInsuranceCompany from './pages/reports/ClaimsByInsuranceCompany';
import ClaimsWithinDateRange from './pages/reports/ClaimsWithinDateRange';
import ClaimsAboveAmount from './pages/reports/ClaimsAboveAmount';
import ClaimsByType from './pages/reports/ClaimsByType';
import ClaimsByAssignedPerson from './pages/reports/ClaimsByAssignedPerson';
import ClaimsByPolicyNumber from './pages/reports/ClaimsByPolicyNumber';

import ClaimsByTypeChart from './pages/charts/ClaimsByTypeChart';
import ClaimsByInsuranceCompanyChart from './pages/charts/ClaimsByInsuranceCompanyChart';
import ClaimsByPolicyNumberChart from './pages/charts/ClaimsByPolicyNumberChart';
// import ClaimsWithinDateRangeChart from './pages/charts/ClaimsWithinDateRangeChart';
import ClaimsByAssignedPersonChart from './pages/charts/ClaimsByAssignedPersonChart';

function App() {
  return (
    <div style={{ backgroundColor: 'white', minHeight: '100vh', minWidth: '100vw' }} >
      <Router>
        <Navbar />
        <Routes>
          {/* Public Routes */}
          <Route path="/" element={<Home />} />
          <Route path="/home" element={<Home />} />
          <Route path="/services" element={<Services />} />
          <Route path="/about" element={<AboutUs />} />
          <Route path="/contact" element={<ContactUs />} />
          <Route path="/login" element={<Login />} />

          {/* Dashboards */}
          <Route path="/admin" element={<AdminDashboard />}>
            <Route index element={<div>Welcome, Admin!</div>} />
            <Route path="create-account" element={<CreateAccount />} />
            <Route path="all-accounts" element={<AllAccounts />} />
            <Route path="approve-account" element={<AllActiveAccounts />} />
            <Route path="suspend-account" element={<AllInactiveAccounts />} />
            <Route path="create-case" element={<CreateClaimCase />} />
            <Route path="add-company" element={<AddCompany />} />
            <Route path="all-cases" element={<AllClaimCases />} />
            <Route path="all-company" element={<AllCompanyDetails />} />
            <Route path="report-all-claims" element={<AllClaimsReport />} />
            <Route path="report-by-insurance" element={<ClaimsByInsuranceCompany />} />
            <Route path="report-by-date" element={<ClaimsWithinDateRange />} />
            <Route path="report-high-value" element={<ClaimsAboveAmount />} />
            <Route path="report-by-type" element={<ClaimsByType />} />
            <Route path="report-by-assigned" element={<ClaimsByAssignedPerson />} />
            <Route path="report-by-policy" element={<ClaimsByPolicyNumber />} />
            <Route path="chart-by-type" element={<ClaimsByTypeChart />} />
            <Route path="chart-by-insurance" element={<ClaimsByInsuranceCompanyChart />} />
            <Route path="chart-by-assigned" element={<ClaimsByAssignedPersonChart />} />
            <Route path="chart-by-policy" element={<ClaimsByPolicyNumberChart />} />
          </Route>

          <Route path="/manager" element={<ManagerDashboard />} >
            <Route path="create-case" element={<CreateClaimCase />} />
            <Route path="add-company" element={<AddCompany />} />
            <Route path="all-cases" element={<AllClaimCases />} />
            <Route path="all-company" element={<AllCompanyDetails />} />
            
            <Route path="create-account" element={<CreateAccount />} />
            {/* <Route path="approve-account" element={<AllActiveAccounts />} /> */}
            {/* <Route path="suspend-account" element={<AllInactiveAccounts />} /> */}
            <Route path="all-accounts" element={<AllAccounts />} />

            <Route path="report-all-claims" element={<AllClaimsReport />} />
            <Route path="report-by-insurance" element={<ClaimsByInsuranceCompany />} />
            <Route path="report-by-date" element={<ClaimsWithinDateRange />} />
            <Route path="report-high-value" element={<ClaimsAboveAmount />} />
            <Route path="report-by-type" element={<ClaimsByType />} />
            <Route path="report-by-assigned" element={<ClaimsByAssignedPerson />} />
            <Route path="report-by-policy" element={<ClaimsByPolicyNumber />} />

            <Route path="chart-by-type" element={<ClaimsByTypeChart />} />
            <Route path="chart-by-insurance" element={<ClaimsByInsuranceCompanyChart />} />
            {/* <Route path="chart-by-date" element={<ClaimsWithinDateRangeChart />} /> */}
            <Route path="chart-by-assigned" element={<ClaimsByAssignedPersonChart />} />
            <Route path="chart-by-policy" element={<ClaimsByPolicyNumberChart />} />

            <Route path="reports" element={<div>Reports Section</div>} />
            <Route path="charts" element={<div>Charts Overview</div>} />
            <Route path="monthly-chart" element={<div>Monthly Insurance Chart</div>} />
            <Route path="pie-chart" element={<div>All Cases Pie Chart</div>} />
          </Route>

          {/* User Details */}
          <Route path="/user/:username" element={<UserDetails />} />
          <Route path="/user/:userName/update" element={<UpdateUserForm />} />
          <Route path="/claim/:claimNumber" element={<ClaimDetailsPage />} />
          <Route path="/company/:id" element={<ViewCompanyDetails />} />
          <Route path="/insured-questionnaire/:claimNumber" element={<InsuredQuestionnaire />} />
          <Route path="/family-dr/:claimNumber" element={<FamilyDoctorForm />} />
          <Route path="/treating-dr/:claimNumber" element={<TreatingDoctorForm />} />

          {/* Operations Dashboard with Nested Routes */}
          <Route path="/dashboard" element={<OperationsDashboard />}>
            {/* <Route path="create-case" element={<CreateClaimCase />} /> */}
            {/* <Route path="add-company" element={<AddCompany />} /> */}
            <Route path="all-cases" element={<AllClaimCases />} />
            {/* <Route path="all-company" element={<AllCompanyDetails />} /> */}
            
            {/* <Route path="create-account" element={<CreateAccount />} /> */}
            {/* <Route path="approve-account" element={<div>Approve Account Content</div>} />
            <Route path="suspend-account" element={<div>Suspend Account Info</div>} /> */}
            {/* <Route path="approve-account" element={<AllActiveAccounts />} /> */}
            {/* <Route path="suspend-account" element={<AllInactiveAccounts />} /> */}
            <Route path="all-accounts" element={<AllAccounts />} />

            {/* // Inside the <Route path="/dashboard" element={<OperationsDashboard />} >: */}
            <Route path="report-all-claims" element={<AllClaimsReport />} />
            <Route path="report-by-insurance" element={<ClaimsByInsuranceCompany />} />
            <Route path="report-by-date" element={<ClaimsWithinDateRange />} />
            <Route path="report-high-value" element={<ClaimsAboveAmount />} />
            <Route path="report-by-type" element={<ClaimsByType />} />
            <Route path="report-by-assigned" element={<ClaimsByAssignedPerson />} />
            <Route path="report-by-policy" element={<ClaimsByPolicyNumber />} />

            <Route path="chart-by-type" element={<ClaimsByTypeChart />} />
            <Route path="chart-by-insurance" element={<ClaimsByInsuranceCompanyChart />} />
            {/* <Route path="chart-by-date" element={<ClaimsWithinDateRangeChart />} /> */}
            <Route path="chart-by-assigned" element={<ClaimsByAssignedPersonChart />} />
            <Route path="chart-by-policy" element={<ClaimsByPolicyNumberChart />} />

            <Route path="reports" element={<div>Reports Section</div>} />
            <Route path="charts" element={<div>Charts Overview</div>} />
            <Route path="monthly-chart" element={<div>Monthly Insurance Chart</div>} />
            <Route path="pie-chart" element={<div>All Cases Pie Chart</div>} />
          </Route>

          {/* Fallback */}
          <Route path="*" element={<NotFound />} />
        </Routes>
      </Router>
    </div>
  );
}

export default App;
