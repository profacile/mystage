import { ComponentFixture, TestBed } from '@angular/core/testing';
import { of } from 'rxjs';

import { Applications } from './applications';
import { ApplicationService } from '../../../core/services/application';
import { InternshipService } from '../../../core/services/internship';

describe('Applications', () => {
  let component: Applications;
  let fixture: ComponentFixture<Applications>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [Applications],
      providers: [
        {
          provide: ApplicationService,
          useValue: {
            getApplicationsForInternship: () => of({
              content: [],
              page: 0,
              size: 20,
              totalElements: 0,
              totalPages: 0,
              last: true
            })
          }
        },
        {
          provide: InternshipService,
          useValue: { getById: () => of(null) }
        }
      ]
    }).compileComponents();

    fixture = TestBed.createComponent(Applications);
    component = fixture.componentInstance;
    await fixture.whenStable();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
