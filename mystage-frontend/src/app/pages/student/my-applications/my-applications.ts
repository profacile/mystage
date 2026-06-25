import { Component, OnInit, signal } from '@angular/core';
import { RouterLink } from '@angular/router';
import { DatePipe } from '@angular/common';
import { ApplicationService } from '../../../core/services/application';
import { ToastService } from '../../../core/services/toast';
import { ApplicationResponse, ApplicationStatus } from '../../../core/models/application';

@Component({
  selector: 'app-my-applications',
  imports: [RouterLink, DatePipe],
  templateUrl: './my-applications.html',
  styleUrl: './my-applications.css'
})
export class MyApplications implements OnInit {

  applications = signal<ApplicationResponse[]>([]);
  loading      = signal(true);
  selectedId   = signal<number | null>(null);

  constructor(
    private applicationService: ApplicationService,
    private toast: ToastService
  ) {}

  ngOnInit() {
    this.applicationService.getMyApplications().subscribe({
      next: (res) => {
        this.applications.set(res.content);
        this.loading.set(false);
      },
      error: () => this.loading.set(false)
    });
  }

  toggleDetail(id: number) {
    this.selectedId.update(current => current === id ? null : id);
  }

  withdraw(applicationId: number) {
    if (!confirm('Se désister de cette candidature ?')) return;
    this.applicationService.withdraw(applicationId).subscribe({
      next: () => {
        this.applications.update(list => list.filter(a => a.id !== applicationId));
        if (this.selectedId() === applicationId) this.selectedId.set(null);
        this.toast.success('Candidature retirée.');
      }
    });
  }

  canWithdraw(status: ApplicationStatus): boolean {
    return status === 'PENDING';
  }

  statusLabel(status: ApplicationStatus): string {
    const map: Record<ApplicationStatus, string> = {
      PENDING:  '⏳ En attente',
      REVIEWED: '👀 En cours',
      ACCEPTED_BY_COMPANY: 'Accepte par l entreprise',
      MATCH_CONFIRMED: 'Match confirme',
      REJECTED: 'Refuse',
      DECLINED_BY_STUDENT: 'Decline'
    };
    return map[status];
  }

  statusClass(status: ApplicationStatus): string {
    const map: Record<ApplicationStatus, string> = {
      PENDING:  'bg-gray-100 text-gray-600',
      REVIEWED: 'bg-blue-100 text-blue-700',
      ACCEPTED_BY_COMPANY: 'bg-green-100 text-green-700',
      MATCH_CONFIRMED: 'bg-emerald-100 text-emerald-700',
      REJECTED: 'bg-red-100 text-red-600',
      DECLINED_BY_STUDENT: 'bg-orange-100 text-orange-700'
    };
    return map[status];
  }
}
