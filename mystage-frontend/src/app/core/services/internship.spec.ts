import { TestBed } from '@angular/core/testing';
import { provideHttpClient } from '@angular/common/http';

import { InternshipService } from './internship';

describe('InternshipService', () => {
  let service: InternshipService;

  beforeEach(() => {
    TestBed.configureTestingModule({ providers: [provideHttpClient()] });
    service = TestBed.inject(InternshipService);
  });

  it('should be created', () => {
    expect(service).toBeTruthy();
  });
});
