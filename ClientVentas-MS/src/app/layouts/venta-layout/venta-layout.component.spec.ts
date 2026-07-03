import { ComponentFixture, TestBed } from '@angular/core/testing';

import { VentaLayoutComponent } from './venta-layout.component';

describe('VentaLayoutComponent', () => {
  let component: VentaLayoutComponent;
  let fixture: ComponentFixture<VentaLayoutComponent>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [VentaLayoutComponent]
    })
    .compileComponents();

    fixture = TestBed.createComponent(VentaLayoutComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
