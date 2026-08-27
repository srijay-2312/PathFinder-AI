"use client";

import Link from "next/link";
import { FormEvent, useState } from "react";
import { useRouter } from "next/navigation";

type AuthMode = "login" | "register" | "forgot" | "reset";

type AuthResponse = {
  accessToken: string;
  user: { onboardingComplete: boolean } & Record<string, unknown>;
};

const copy: Record<AuthMode, { title: string; subtitle: string }> = {
  login: { title: "Welcome back", subtitle: "Continue from the skill waiting for you." },
  register: { title: "Create your learner profile", subtitle: "Start with where you are and where you want to go." },
  forgot: { title: "Reset your password", subtitle: "Enter your registered email to receive a secure reset link." },
  reset: { title: "Choose a new password", subtitle: "Create a strong password you have not used before." },
};

export default function AuthExperience({ mode }: { mode: AuthMode }) {
  const router = useRouter();
  const [busy, setBusy] = useState(false);
  const [sent, setSent] = useState(false);
  const [resetUrl, setResetUrl] = useState("");
  const [error, setError] = useState("");
  const [showPassword, setShowPassword] = useState(false);
  const [showConfirm, setShowConfirm] = useState(false);

  async function submit(event: FormEvent<HTMLFormElement>) {
    event.preventDefault();
    setError("");
    const form = new FormData(event.currentTarget);
    if ((mode === "register" || mode === "reset") && form.get("password") !== form.get("confirm")) {
      setError("Passwords do not match.");
      return;
    }
    setBusy(true);
    try {
      const payload = mode === "register"
        ? { fullName: form.get("fullName"), email: form.get("email"), password: form.get("password") }
        : mode === "login"
          ? { email: form.get("email"), password: form.get("password") }
          : mode === "forgot"
            ? { email: form.get("email") }
            : { token: new URLSearchParams(window.location.search).get("token"), newPassword: form.get("password") };

      if (mode === "reset" && !payload.token) throw new Error("This reset link is missing its security token.");

      const action = mode === "forgot" ? "forgot-password" : mode === "reset" ? "reset-password" : mode;
      const response = await fetch(`/api/auth/${action}`, {
        method: "POST",
        headers: { "Content-Type": "application/json" },
        body: JSON.stringify(payload),
      });
      const result = await response.json().catch(() => ({}));
      if (!response.ok) throw new Error(result.message || "Unable to complete this request. Please try again.");

      if (mode === "forgot") {
        setResetUrl(result.developmentResetUrl || "");
        setSent(true);
        return;
      }
      if (mode === "reset") {
        router.push("/login?passwordReset=success");
        return;
      }

      const auth = result as AuthResponse;
      const remember = mode === "login" && form.get("remember") === "on";
      const storage = remember ? localStorage : sessionStorage;
      const otherStorage = remember ? sessionStorage : localStorage;
      otherStorage.removeItem("pf_token");
      otherStorage.removeItem("pf_user");
      storage.setItem("pf_token", auth.accessToken);
      storage.setItem("pf_user", JSON.stringify(auth.user));
      router.push(auth.user.onboardingComplete ? "/dashboard" : "/onboarding");
    } catch (cause) {
      setError(cause instanceof Error ? cause.message : "Unable to complete this request. Please try again.");
    } finally {
      setBusy(false);
    }
  }

  return (
    <main className={`auth-layout auth-${mode}`}>
      <header className="register-topbar"><Link className="brand" href="/"><span className="brand-mark">P</span><span>PathFinder <b>AI</b></span></Link><p>{mode === "register" ? "Already learning with us?" : mode === "login" ? "Beginning a new journey?" : "Remembered your password?"} <Link href={mode === "register" ? "/login" : mode === "login" ? "/register" : "/login"}>{mode === "register" ? "Sign in" : mode === "login" ? "Create an account" : "Return to sign in"}</Link></p></header>
      <div className="learning-route" aria-hidden="true">{mode === "register" ? <><span className="route-node goal"><i>01</i><b>Your goal</b></span><span className="route-node skills"><i>02</i><b>Your skills</b></span><span className="route-node path"><i>03</i><b>Your path</b></span></> : mode === "login" ? <><span className="route-node goal"><i>✓</i><b>Your progress</b></span><span className="route-node skills"><i>→</i><b>Current skill</b></span><span className="route-node path"><i>⌁</i><b>Next unlock</b></span></> : <><span className="route-node goal"><i>1</i><b>Verify email</b></span><span className="route-node skills"><i>2</i><b>Reset password</b></span><span className="route-node path"><i>3</i><b>Resume path</b></span></>}</div>
      <aside>
        <Link className="brand" href="/"><span className="brand-mark">P</span><span>PathFinder <b>AI</b></span></Link>
        <div><span>PATHFINDER PRINCIPLE</span><h2>Progress should be earned, explained, and preserved.</h2><p>Your next skill unlocks only after the current one meets its completion standard.</p></div>
      </aside>
      <section>
        <div className="auth-card">
          <header><span>{mode === "register" ? "BEGIN YOUR JOURNEY" : mode === "login" ? "CONTINUE YOUR JOURNEY" : "LEARNER ACCESS"}</span><h1>{copy[mode].title}</h1><p>{copy[mode].subtitle}</p>{mode === "register" && <div className="registration-steps" aria-label="Registration journey"><span className="active"><i>1</i>Profile</span><b /><span><i>2</i>Goal</span><b /><span><i>3</i>Path</span></div>}{mode === "login" && <div className="login-journey-note"><span>↗</span><p><b>Your learning path is preserved.</b><small>Sign in to resume from your current skill and milestone.</small></p></div>}</header>
          {sent ? (
            <div className="auth-success"><span>✓</span><h2>Reset link prepared</h2><p>If an account exists for that email, its password-reset request has been prepared.</p>{resetUrl && <a className="auth-reset-link" href={resetUrl}>Open development reset link</a>}<Link className="primary-button" href="/login">Return to sign in</Link></div>
          ) : (
            <form onSubmit={submit}>
              {error && <p className="auth-error" role="alert">{error}</p>}
              {mode === "register" && <label>Full name<input name="fullName" autoComplete="name" required placeholder="Your full name" /></label>}
              {mode !== "reset" && <label>Email address<input name="email" type="email" autoComplete="email" required placeholder="you@example.com" /></label>}
              {(mode === "login" || mode === "register" || mode === "reset") && <PasswordField label={mode === "reset" ? "New password" : "Password"} name="password" visible={showPassword} onToggle={() => setShowPassword((current) => !current)} autoComplete={mode === "login" ? "current-password" : "new-password"} placeholder="At least 8 characters" />}
              {(mode === "register" || mode === "reset") && <PasswordField label="Confirm password" name="confirm" visible={showConfirm} onToggle={() => setShowConfirm((current) => !current)} autoComplete="new-password" placeholder="Repeat your password" />}
              {mode === "login" && <div className="auth-options"><label><input name="remember" type="checkbox" /> Remember me</label><Link href="/forgot-password">Forgot password?</Link></div>}
              <button className="primary-button auth-submit" disabled={busy}>{busy ? "Please wait…" : mode === "login" ? "Sign in" : mode === "register" ? "Create account" : mode === "forgot" ? "Send reset link" : "Update password"}</button>
            </form>
          )}
          {!sent && <footer>{mode === "login" ? <>New to PathFinder AI? <Link href="/register">Create an account</Link></> : mode === "register" ? <>Already registered? <Link href="/login">Sign in</Link></> : <Link href="/login">← Return to sign in</Link>}</footer>}
        </div>
      </section>
    </main>
  );
}

function PasswordField({ label, name, visible, onToggle, autoComplete, placeholder }: { label: string; name: string; visible: boolean; onToggle: () => void; autoComplete: string; placeholder: string }) {
  return <label>{label}<span className="password-field"><input name={name} type={visible ? "text" : "password"} autoComplete={autoComplete} minLength={8} required placeholder={placeholder} /><button type="button" onClick={onToggle} aria-label={visible ? `Hide ${label.toLowerCase()}` : `Show ${label.toLowerCase()}`} aria-pressed={visible}><EyeIcon hidden={visible} /></button></span></label>;
}

function EyeIcon({ hidden }: { hidden: boolean }) {
  return <svg viewBox="0 0 24 24" aria-hidden="true"><path d="M2.5 12s3.5-5.5 9.5-5.5 9.5 5.5 9.5 5.5-3.5 5.5-9.5 5.5S2.5 12 2.5 12Z" /><circle cx="12" cy="12" r="2.7" />{hidden && <path className="eye-slash" d="m4 4 16 16" />}</svg>;
}
