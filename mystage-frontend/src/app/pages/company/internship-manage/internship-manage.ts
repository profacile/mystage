import { Component, OnInit, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { RouterLink } from '@angular/router';
import { InternshipService } from '../../../core/services/internship';
import { ToastService } from '../../../core/services/toast';
import { InternshipResponse, CreateInternshipRequest, UpdateInternshipRequest, InternshipType, INTERNSHIP_TYPE_LABELS } from '../../../core/models/internship';
import { SECTOR_OPTIONS } from '../../../core/models/sector';

@Component({
  selector: 'app-internship-manage',
  imports: [FormsModule, RouterLink],
  templateUrl: './internship-manage.html',
  styleUrl: './internship-manage.css'
})
export class InternshipManage implements OnInit {

  internships  = signal<InternshipResponse[]>([]);
  loading      = signal(true);
  showForm     = signal(false);
  saving       = signal(false);
  errorMessage = signal('');
  skillsInput  = '';
  sectorOptions = SECTOR_OPTIONS;

  // ── Edition ──────────────────────────────
  readonly internshipTypes: InternshipType[] = ['ACADEMIC', 'PROFESSIONAL', 'WORK_STUDY'];
  readonly typeLabels = INTERNSHIP_TYPE_LABELS;

  editingId      = signal<number | null>(null);
  editForm: UpdateInternshipRequest = {};
  editSkillsInput = '';
  editSaving     = signal(false);

  form: CreateInternshipRequest = {
    title: '', description: '', remote: 'ON_SITE', internshipType: 'ACADEMIC', paid: false
  };

  constructor(
    private internshipService: InternshipService,
    private toast: ToastService
  ) {}

  ngOnInit() {
    this.internshipService.getMyInternships().subscribe({
      next: (res) => {
        this.internships.set(res.content);
        this.loading.set(false);
      },
      error: () => this.loading.set(false)
    });
  }

  // ── Création ─────────────────────────────

  createInternship() {
    this.saving.set(true);
    this.errorMessage.set('');
    this.form.requiredSkills = this.skillsInput
      .split(',').map(s => s.trim()).filter(s => s);

    this.internshipService.create(this.form).subscribe({
      next: (res) => {
        this.internships.update(list => [res, ...list]);
        this.saving.set(false);
        this.showForm.set(false);
        this.resetForm();
        this.toast.success('Offre créée en brouillon !');
      },
      error: () => {
        this.saving.set(false);
        this.errorMessage.set('Une erreur est survenue');
        this.toast.error('Erreur lors de la création');
      }
    });
  }

  // ── Edition ──────────────────────────────

  startEdit(internship: InternshipResponse) {
    this.editingId.set(internship.id);
    this.editForm = {
      title:         internship.title,
      description:   internship.description,
      location:      internship.location,
      remote:        internship.remote,
      startDate:     internship.startDate,
      durationWeeks: internship.durationWeeks,
      sector:        internship.sector,
      requiredSkills: [...internship.requiredSkills],
      internshipType: internship.internshipType,
      paid:          internship.paid,
      monthlyCompensation: internship.monthlyCompensation
    };
    this.editSkillsInput = internship.requiredSkills.join(', ');
    // Fermer le formulaire de création si ouvert
    this.showForm.set(false);
  }

  cancelEdit() {
    this.editingId.set(null);
    this.editForm = {};
    this.editSkillsInput = '';
  }

  saveEdit() {
    const id = this.editingId();
    if (!id) return;
    this.editSaving.set(true);
    this.editForm.requiredSkills = this.editSkillsInput
      .split(',').map(s => s.trim()).filter(s => s);

    this.internshipService.update(id, this.editForm).subscribe({
      next: (res) => {
        this.internships.update(list => list.map(i => i.id === id ? res : i));
        this.editSaving.set(false);
        this.editingId.set(null);
        this.toast.success('Offre mise à jour !');
      },
      error: () => {
        this.editSaving.set(false);
        this.toast.error('Erreur lors de la mise à jour');
      }
    });
  }

  // ── Actions ──────────────────────────────

  publish(id: number) {
    this.internshipService.publish(id).subscribe({
      next: (res) => {
        this.internships.update(list => list.map(i => i.id === id ? res : i));
        this.toast.success('Offre publiée ! 🎉');
      },
      error: () => this.toast.error('Erreur lors de la publication')
    });
  }

  close(id: number) {
    this.internshipService.close(id).subscribe({
      next: (res) => {
        this.internships.update(list => list.map(i => i.id === id ? res : i));
        this.toast.info('Offre clôturée.');
      },
      error: () => this.toast.error('Erreur lors de la clôture')
    });
  }

  delete(id: number) {
    this.internshipService.delete(id).subscribe({
      next: () => {
        this.internships.update(list => list.filter(i => i.id !== id));
        if (this.editingId() === id) this.cancelEdit();
        this.toast.success('Offre supprimée.');
      },
      error: () => this.toast.error('Erreur lors de la suppression')
    });
  }

  resetForm() {
    this.form = { title: '', description: '', remote: 'ON_SITE', internshipType: 'ACADEMIC', paid: false };
    this.skillsInput = '';
  }
}
