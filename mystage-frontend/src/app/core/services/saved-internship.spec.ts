import { TestBed } from '@angular/core/testing';
import { provideHttpClient } from '@angular/common/http';

import { SavedInternshipService } from './saved-internship';

describe('SavedInternshipService', () => {
  let service: SavedInternshipService;

  beforeEach(() => {
    TestBed.configureTestingModule({ providers: [provideHttpClient()] });
    service = TestBed.inject(SavedInternshipService);
  });

  it('should be created', () => {
    expect(service).toBeTruthy();
  });
});
