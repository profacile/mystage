import { ComponentFixture, TestBed } from '@angular/core/testing';

import { InternshipManage } from './internship-manage';

describe('InternshipManage', () => {
  let component: InternshipManage;
  let fixture: ComponentFixture<InternshipManage>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [InternshipManage],
    }).compileComponents();

    fixture = TestBed.createComponent(InternshipManage);
    component = fixture.componentInstance;
    await fixture.whenStable();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
