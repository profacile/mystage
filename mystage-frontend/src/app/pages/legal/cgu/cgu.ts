import { Component } from '@angular/core';
import { RouterLink } from '@angular/router';
import { SeoService } from '../../../core/services/seo';

@Component({
  selector: 'app-cgu',
  imports: [RouterLink],
  templateUrl: './cgu.html',
  styleUrl: './cgu.css'
})
export class Cgu {
  constructor(private seo: SeoService) {
    this.seo.setPage("Conditions générales d'utilisation");
  }
}
