"use client";

import Link from "next/link";
import { useRef, useState } from "react";

type InfoPanel = "how" | "difference";

const panelContent = {
  how: {
    eyebrow: "HOW PATHFINDER WORKS",
    title: "One focused step at a time.",
    intro: "Your goal becomes a clear learning sequence with evidence-based checkpoints between every skill.",
    points: [
      ["Describe your destination", "Share your career goal, current knowledge, and available learning time."],
      ["Get an explainable path", "PathFinder identifies skill gaps and arranges prerequisites in the right order."],
      ["Prove your progress", "Lessons, practice, a project, and an assessment create measurable evidence."],
      ["Unlock what comes next", "Only the next required skill becomes active after the current one is completed."],
    ],
  },
  difference: {
    eyebrow: "WHY PATHFINDER IS DIFFERENT",
    title: "A journey, not a course list.",
    intro: "PathFinder protects your focus with progressive skill unlocking and clear completion rules.",
    points: [
      ["One active skill", "You always know exactly what to work on now."],
      ["No random recommendations", "Every skill must support your selected career goal."],
      ["Visible reasoning", "Each step explains why it belongs and what it unlocks."],
      ["Verified completion", "Progress depends on learning evidence, not simply opening a lesson."],
    ],
  },
} as const;

export default function Home() {
  const [activePanel, setActivePanel] = useState<InfoPanel>("how");
  const dialogRef = useRef<HTMLDialogElement>(null);

  const openPanel = (panel: InfoPanel) => {
    setActivePanel(panel);
    dialogRef.current?.showModal();
  };
  const closePanel = () => dialogRef.current?.close();
  const content = panelContent[activePanel];

  return (
    <main className="landing-shell minimal-landing">
      <header className="public-nav">
        <Link className="brand" href="/" aria-label="PathFinder AI home">
          <span className="brand-mark">P</span>
          <span>PathFinder <b>AI</b></span>
        </Link>
        <div className="public-actions">
          <Link className="secondary-button small" href="/register">Register</Link>
          <Link className="primary-button small" href="/login">Login</Link>
        </div>
      </header>

      <section className="landing-hero">
        <div className="hero-copy">
          <h1>Know exactly what to learn next.</h1>
          <div className="hero-actions">
            <button className="secondary-button" type="button" onClick={() => openPanel("how")}>See how it works</button>
          </div>
        </div>
      </section>

      <dialog
        className="info-dialog"
        ref={dialogRef}
        aria-labelledby="info-dialog-title"
        onClick={(event) => {
          if (event.target === event.currentTarget) closePanel();
        }}
      >
        <div className="info-dialog-card">
          <header>
            <div><span>{content.eyebrow}</span><h2 id="info-dialog-title">{content.title}</h2></div>
            <button type="button" onClick={closePanel} aria-label="Close information box">×</button>
          </header>
          <p className="info-dialog-intro">{content.intro}</p>
          <ol>
            {content.points.map(([title, detail], index) => (
              <li key={title}>
                <span>{String(index + 1).padStart(2, "0")}</span>
                <div><h3>{title}</h3><p>{detail}</p></div>
              </li>
            ))}
          </ol>
          <button className="primary-button info-dialog-action" type="button" onClick={closePanel}>Got it</button>
        </div>
      </dialog>
    </main>
  );
}
