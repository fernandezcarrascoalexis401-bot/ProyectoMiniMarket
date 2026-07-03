import { ComponentFixture, TestBed } from '@angular/core/testing';

import { StockAlertas } from './stock-alertas';

describe('StockAlertas', () => {
  let component: StockAlertas;
  let fixture: ComponentFixture<StockAlertas>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [StockAlertas],
    }).compileComponents();

    fixture = TestBed.createComponent(StockAlertas);
    component = fixture.componentInstance;
    await fixture.whenStable();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
