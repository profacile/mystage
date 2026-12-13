import { Component, OnInit, signal } from '@angular/core';
import { RouterLink } from '@angular/router';
import { FormsModule } from '@angular/forms';
import { AdminService, UserResponse } from '../../../core/services/admin';
import { ToastService } from '../../../core/services/toast';
import { SlicePipe } from '@angular/common';

@Component({
  selector: 'app-user-list',
  imports: [RouterLink, FormsModule,SlicePipe],
  templateUrl: './user-list.html',
  styleUrl: './user-list.css'
})
export class UserList implements OnInit {

  users        = signal<UserResponse[]>([]);
  loading      = signal(true);
  currentPage  = signal(0);
  totalPages   = signal(0);
  totalElements = signal(0);
  editingId    = signal<number | null>(null);
  editRole     = '';
  editEnabled  = true;
  searchEmail  = '';

  constructor(
    private adminService: AdminService,
    private toast: ToastService
  ) {}

  ngOnInit() {
    this.loadUsers();
  }

  loadUsers() {
    this.loading.set(true);
    this.adminService.getUsers(this.currentPage(), 20).subscribe({
      next: (res) => {
        this.users.set(res.content);
        this.totalPages.set(res.totalPages);
        this.totalElements.set(res.totalElements);
        this.loading.set(false);
      },
      error: () => this.loading.set(false)
    });
  }

  startEdit(user: UserResponse) {
    this.editingId.set(user.id);
    this.editRole    = user.role;
    this.editEnabled = user.enabled;
  }

  cancelEdit() {
    this.editingId.set(null);
  }

  saveEdit(userId: number) {
    this.adminService.updateUser(userId, {
      role: this.editRole,
      enabled: this.editEnabled
    }).subscribe({
      next: (updated) => {
        this.users.update(list => list.map(u => u.id === userId ? updated : u));
        this.editingId.set(null);
        this.toast.success('Utilisateur mis à jour !');
      },
      error: () => this.toast.error('Erreur lors de la mise à jour')
    });
  }

  deleteUser(id: number) {
    if (!confirm('Supprimer cet utilisateur définitivement ?')) return;
    this.adminService.deleteUser(id).subscribe({
      next: () => {
        this.users.update(list => list.filter(u => u.id !== id));
        this.totalElements.update(n => n - 1);
        this.toast.success('Utilisateur supprimé.');
      },
      error: () => this.toast.error('Erreur lors de la suppression')
    });
  }

  goToPage(page: number) {
    if (page < 0 || page >= this.totalPages()) return;
    this.currentPage.set(page);
    this.loadUsers();
  }

  get filteredUsers() {
    if (!this.searchEmail) return this.users();
    return this.users().filter(u =>
      u.email.toLowerCase().includes(this.searchEmail.toLowerCase())
    );
  }

  roleClass(role: string): string {
    const map: Record<string, string> = {
      STUDENT:  'bg-blue-100 text-blue-700',
      COMPANY:  'bg-purple-100 text-purple-700',
      SCHOOL:   'bg-teal-100 text-teal-700',
      ADMIN:    'bg-red-100 text-red-700'
    };
    return map[role] ?? 'bg-gray-100 text-gray-600';
  }
}
