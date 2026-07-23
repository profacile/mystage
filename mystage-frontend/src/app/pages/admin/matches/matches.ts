import { Component, OnInit, signal } from '@angular/core';
import { DatePipe } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { RouterLink } from '@angular/router';
import { AdminService } from '../../../core/services/admin';
import { ApplicationAdminStatus, ApplicationResponse } from '../../../core/models/application';
import { ToastService } from '../../../core/services/toast';

@Component({
  selector: 'app-admin-matches',
  imports: [DatePipe, FormsModule, RouterLink],
  templateUrl: './matches.html',
  styleUrl: './matches.css'
})
export class AdminMatches implements OnInit {

  matches = signal<ApplicationResponse[]>([]);
  loading = signal(true);
  savingId = signal<number | null>(null);

  adminStatuses: ApplicationAdminStatus[] = [
    'NOT_STARTED',
    'CONTACTED_BOTH',
    'DOCUMENTS_REQUESTED',
    'DOCUMENTS_RECEIVED',
    'DOCUMENTS_VALIDATED',
    'READY_TO_START',
    'BLOCKED'
  ];

  constructor(
    private adminService: AdminService,
    private toast: ToastService
  ) {}

  ngOnInit() {
    this.loadMatches();
  }

  loadMatches() {
    this.loading.set(true);
    this.adminService.getMatches().subscribe({
      next: (res) => {
        this.matches.set(res.content);
        this.loading.set(false);
      },
      error: () => this.loading.set(false)
    });
  }

  save(match: ApplicationResponse) {
    this.savingId.set(match.id);
    this.adminService.updateApplicationFollowUp(match.id, {
      adminStatus: match.adminStatus,
      adminNotes: match.adminNotes
    }).subscribe({
      next: (updated) => {
        this.matches.update(list => list.map(item => item.id === updated.id ? updated : item));
        this.savingId.set(null);
        this.toast.success('Suivi administratif mis a jour.');
      },
      error: () => this.savingId.set(null)
    });
  }

  adminStatusLabel(status: ApplicationAdminStatus): string {
    const labels: Record<ApplicationAdminStatus, string> = {
      NOT_STARTED: 'A traiter',
      CONTACTED_BOTH: 'Etudiant et entreprise contactes',
      DOCUMENTS_REQUESTED: 'Documents demandes',
      DOCUMENTS_RECEIVED: 'Documents recus',
      DOCUMENTS_VALIDATED: 'Documents valides',
      READY_TO_START: 'Pret a demarrer',
      BLOCKED: 'Bloque'
    };
    return labels[status];
  }

  adminStatusClass(status: ApplicationAdminStatus): string {
    const classes: Record<ApplicationAdminStatus, string> = {
      NOT_STARTED: 'bg-gray-100 text-gray-700',
      CONTACTED_BOTH: 'bg-indigo-100 text-indigo-700',
      DOCUMENTS_REQUESTED: 'bg-blue-100 text-blue-700',
      DOCUMENTS_RECEIVED: 'bg-amber-100 text-amber-700',
      DOCUMENTS_VALIDATED: 'bg-emerald-100 text-emerald-700',
      READY_TO_START: 'bg-green-100 text-green-700',
      BLOCKED: 'bg-red-100 text-red-700'
    };
    return classes[status];
  }
}
