import { Injectable } from '@angular/core';
import { Title, Meta } from '@angular/platform-browser';

@Injectable({ providedIn: 'root' })
export class SeoService {

  private readonly siteName = 'StageFacile';
  private readonly defaultDescription = 'StageFacile connecte les étudiants belges avec les entreprises qui proposent des stages de qualité.';

  constructor(private title: Title, private meta: Meta) {}

  setPage(pageTitle: string, description?: string) {
    this.title.setTitle(`${pageTitle} — ${this.siteName}`);
    this.meta.updateTag({
      name: 'description',
      content: description || this.defaultDescription
    });
  }

  setInternship(title: string, company: string, location?: string) {
    this.title.setTitle(`${title} chez ${company} — ${this.siteName}`);
    this.meta.updateTag({
      name: 'description',
      content: `Stage ${title} chez ${company}${location ? ' à ' + location : ''} sur StageFacile.`
    });
  }

  setDefault() {
    this.title.setTitle(this.siteName);
    this.meta.updateTag({ name: 'description', content: this.defaultDescription });
  }
}
