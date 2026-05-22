import { Component, OnInit, signal } from '@angular/core';
import { RouterLink } from '@angular/router';
import { AdminService } from '../../../core/services/admin';

@Component({
  selector: 'app-dashboard',
  imports: [RouterLink],
  templateUrl: './dashboard.html',
  styleUrl: './dashboard.css'
})
export class Dashboard implements OnInit {

  totalUsers    = signal(0);
  totalStudents = signal(0);
  totalCompanies = signal(0);
  loading       = signal(true);

  constructor(private adminService: AdminService) {}

  ngOnInit() {
    this.adminService.getUsers(0, 1000).subscribe({
      next: (res) => {
        this.totalUsers.set(res.totalElements);
        this.totalStudents.set(res.content.filter(u => u.role === 'STUDENT').length);
        this.totalCompanies.set(res.content.filter(u => u.role === 'COMPANY').length);
        this.loading.set(false);
      },
      error: () => this.loading.set(false)
    });
  }
}
