import { Component } from '@angular/core';
import { RouterLink } from '@angular/router';
import { SeoService } from '../../../core/services/seo';

@Component({
  selector: 'app-mentions-legales',
  imports: [RouterLink],
  templateUrl: './mentions-legales.html',
  styleUrl: './mentions-legales.css'
})
export class MentionsLegales {
  constructor(private seo: SeoService) {
    this.seo.setPage('Mentions légales');
  }
}
