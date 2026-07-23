import { Component } from '@angular/core';
import { RouterLink } from '@angular/router';
import { SeoService } from '../../../core/services/seo';

@Component({
  selector: 'app-confidentialite',
  imports: [RouterLink],
  templateUrl: './confidentialite.html',
  styleUrl: './confidentialite.css'
})
export class Confidentialite {
  constructor(private seo: SeoService) {
    this.seo.setPage('Politique de confidentialité');
  }
}
