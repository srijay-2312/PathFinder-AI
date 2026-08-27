import { Navigate, Route, Routes } from "react-router-dom";
import ProtectedRoute from "./components/ProtectedRoute";
import AppShell from "./components/AppShell";
import LandingPage from "./pages/LandingPage";
import { LoginPage, RegisterPage, ForgotPasswordPage, ResetPasswordPage } from "./pages/AuthPages";
import OnboardingPage from "./pages/OnboardingPage";
import DashboardPage from "./pages/DashboardPage";
import RoadmapPage from "./pages/RoadmapPage";
import SkillPage from "./pages/SkillPage";
import AssistantPage from "./pages/AssistantPage";
import SupportingPage from "./pages/SupportingPage";
import { ProjectPage, AssessmentPage } from "./pages/EvidencePages";

export default function App(){return <Routes>
  <Route path="/" element={<LandingPage/>}/><Route path="/login" element={<LoginPage/>}/><Route path="/register" element={<RegisterPage/>}/><Route path="/forgot-password" element={<ForgotPasswordPage/>}/><Route path="/reset-password" element={<ResetPasswordPage/>}/>
  <Route element={<ProtectedRoute/>}><Route path="/onboarding" element={<OnboardingPage/>}/><Route element={<AppShell/>}><Route path="/dashboard" element={<DashboardPage/>}/><Route path="/path" element={<RoadmapPage/>}/><Route path="/current-skill" element={<SkillPage/>}/><Route path="/assistant" element={<AssistantPage/>}/><Route path="/projects" element={<ProjectPage/>}/><Route path="/assessments" element={<AssessmentPage/>}/><Route path="/progress" element={<SupportingPage type="progress"/>}/><Route path="/history" element={<SupportingPage type="history"/>}/><Route path="/profile" element={<SupportingPage type="profile"/>}/><Route path="/settings" element={<SupportingPage type="settings"/>}/></Route></Route>
  <Route path="*" element={<Navigate to="/" replace/>}/>
</Routes>}
