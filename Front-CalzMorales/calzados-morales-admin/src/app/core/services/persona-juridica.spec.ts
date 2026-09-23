import { TestBed } from '@angular/core/testing';

import { PersonaJuridica } from './persona-juridica';

describe('PersonaJuridica', () => {
  let service: PersonaJuridica;

  beforeEach(() => {
    TestBed.configureTestingModule({});
    service = TestBed.inject(PersonaJuridica);
  });

  it('should be created', () => {
    expect(service).toBeTruthy();
  });
});
