import { Component, OnInit, signal } from '@angular/core';
import { ActivatedRoute, RouterLink } from '@angular/router';
import { DatePipe } from '@angular/common';
import { ApplicationService } from '../../../core/services/application';
import { ApplicationResponse } from '../../../core/models/application';
import { FileUploadService } from '../../../core/services/file-upload';

@Component({
  selector: 'app-application-detail',
  imports: [RouterLink, DatePipe],
  templateUrl: './application-detail.html',
  styleUrl: './application-detail.css'
})
export class ApplicationDetail implements OnInit {

  application = signal<ApplicationResponse | null>(null);
  loading     = signal(true);

  constructor(
    private route: ActivatedRoute,
    private applicationService: ApplicationService,
    public fileUploadService: FileUploadService
  ) {}

  ngOnInit() {
    const id = Number(this.route.snapshot.paramMap.get('id'));
    this.applicationService.getById(id).subscribe({
      next: (res) => {
        this.application.set(res);
        this.loading.set(false);
      },
      error: () => this.loading.set(false)
    });
  }
}
