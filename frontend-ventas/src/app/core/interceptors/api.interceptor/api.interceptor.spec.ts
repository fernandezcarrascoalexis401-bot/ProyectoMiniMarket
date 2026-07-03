import { ComponentFixture, TestBed } from '@angular/core/testing';

import { ApiInterceptor } from './api.interceptor';

describe('ApiInterceptor', () => {
  let component: ApiInterceptor;
  let fixture: ComponentFixture<ApiInterceptor>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [ApiInterceptor],
    }).compileComponents();

    fixture = TestBed.createComponent(ApiInterceptor);
    component = fixture.componentInstance;
    await fixture.whenStable();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
