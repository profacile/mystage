import { InternshipType, RemoteType } from './internship';

export type AlertFrequency = 'DAILY' | 'WEEKLY';

export interface JobAlertResponse {
  id: number;
  keyword?: string;
  sector?: string;
  location?: string;
  remote?: RemoteType;
  internshipType?: InternshipType;
  paidOnly: boolean;
  maxDurationWeeks?: number;
  frequency: AlertFrequency;
  lastSentAt: string;
  createdAt: string;
}

export interface CreateJobAlertRequest {
  keyword?: string;
  sector?: string;
  location?: string;
  remote?: RemoteType;
  internshipType?: InternshipType;
  paidOnly?: boolean;
  maxDurationWeeks?: number;
  frequency: AlertFrequency;
}

/** Résumé lisible d'une alerte, ex. « java · Liège · rémunéré ». */
export function alertLabel(alert: Partial<JobAlertResponse>, typeLabels: Record<string, string>): string {
  const parts: string[] = [];
  if (alert.keyword) parts.push(alert.keyword);
  if (alert.sector) parts.push(alert.sector);
  if (alert.location) parts.push(alert.location);
  if (alert.internshipType) parts.push(typeLabels[alert.internshipType].toLowerCase());
  if (alert.paidOnly) parts.push('rémunéré');
  if (alert.maxDurationWeeks) parts.push(`≤ ${alert.maxDurationWeeks} semaines`);
  return parts.length ? parts.join(' · ') : 'Toutes les offres';
}
