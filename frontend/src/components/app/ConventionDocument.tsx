import { formatDate } from "@/components/app/common";
import type { ConventionStage } from "@/types";
import { NIVEAU_LABELS } from "@/types";

/**
 * Document imprimable de la convention de stage (Annexe 2 de l'énoncé).
 * Extrait de l'écran RH « Aperçu de convention » pour être aussi affiché dans l'espace stagiaire.
 */
export function ConventionDocument({ c }: { c: ConventionStage }) {
  const s = c.candidature;
  return (
    <article className="mx-auto max-w-3xl rounded-xl border bg-card p-10 text-sm leading-relaxed shadow-card print:border-0 print:p-0 print:shadow-none">
      <header className="flex items-start justify-between border-b pb-6">
        <div><p className="font-display text-xl font-semibold text-primary">DevTec</p><p className="text-xs text-muted-foreground">Société de services numériques · Tunis</p></div>
        <div className="text-right"><p className="text-xs text-muted-foreground">Convention n°</p><p className="font-mono text-lg font-semibold">{c.numero}</p><p className="text-xs text-muted-foreground">Établie le {formatDate(c.dateCreation)}</p></div>
      </header>
      <h1 className="my-8 text-center text-2xl font-semibold">Convention de stage</h1>
      <h2 className="mb-2 font-semibold">Article 1 — Le stagiaire</h2>
      <p>{s.prenom} {s.nomCandidate}, niveau {NIVEAU_LABELS[s.niveauEtudes.niveau]}, demeurant à {s.adresse}. Email : {s.email} · Tél. : {s.telephone}.</p>
      <h2 className="mb-2 mt-6 font-semibold">Article 2 — Le projet</h2>
      <p>Le stagiaire est accueilli pour le projet « {c.projet.titre} », du {formatDate(c.projet.dateDebut)} au {formatDate(c.projet.dateFin)}, soit une durée de {c.projet.duree} mois.</p>
      <ul className="mt-2 list-disc pl-6">{c.projet.objectifs.map((o) => <li key={o}>{o}</li>)}</ul>
      <h2 className="mb-2 mt-6 font-semibold">Article 3 — Encadrement</h2>
      <p>Le stage est encadré par {c.mentor ? `${c.mentor.prenom} ${c.mentor.nom} (${c.mentor.specialite})` : "un mentor désigné par DevTec"}.</p>
      <h2 className="mb-2 mt-6 font-semibold">Article 4 — Conditions</h2>
      <p>Le stagiaire est soumis aux horaires et au règlement intérieur de DevTec. Le stage n'ouvre pas droit à un contrat de travail.</p>
      <h2 className="mb-2 mt-6 font-semibold">Article 5 — Obligations</h2>
      <p>Le stagiaire s'engage à réaliser les tâches confiées, à respecter les délais et à remettre un rapport de fin de stage. DevTec s'engage à fournir les moyens nécessaires à la réalisation du projet.</p>
      <h2 className="mb-2 mt-6 font-semibold">Article 6 — Confidentialité</h2>
      <p>Le stagiaire s'engage à ne divulguer aucune information, donnée ou document dont il aurait connaissance pendant et après la durée du stage.</p>
      <div className="mt-14 grid grid-cols-3 gap-6 text-center">
        {["Le stagiaire", "Le mentor", "Le directeur général"].map((r) => (
          <div key={r}><p className="font-medium">{r}</p><div className="mt-2 h-24 rounded-md border border-dashed" /><p className="mt-1 text-xs text-muted-foreground">Signature</p></div>
        ))}
      </div>
    </article>
  );
}
