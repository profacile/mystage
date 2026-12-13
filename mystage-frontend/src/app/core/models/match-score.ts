export interface MatchScoreResponse {
  /** Id de l'offre (vue étudiant) ou de la candidature (vue entreprise). */
  targetId: number;
  score: number;
  matchedSkills: string[];
  missingSkills: string[];
  profileIncomplete: boolean;
}

export function matchLabel(score: number): string {
  if (score >= 70) return 'Très compatible';
  if (score >= 40) return 'Compatible';
  return 'Peu compatible';
}

export function matchClass(score: number): string {
  if (score >= 70) return 'bg-green-100 text-green-700';
  if (score >= 40) return 'bg-amber-100 text-amber-700';
  return 'bg-gray-100 text-gray-600';
}

/** Infobulle : compétences présentes / manquantes. */
export function matchTooltip(m: MatchScoreResponse): string {
  const parts: string[] = [];
  if (m.matchedSkills.length) parts.push(`Atouts : ${m.matchedSkills.join(', ')}`);
  if (m.missingSkills.length) parts.push(`Manquant : ${m.missingSkills.join(', ')}`);
  return parts.join(' — ') || 'Score basé sur la filière et les compétences';
}
