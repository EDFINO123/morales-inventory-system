import { TestBed } from '@angular/core/testing';

import { PersonaNatural } from './persona-natural';

describe('PersonaNatural', () => {
  let service: PersonaNatural;

  beforeEach(() => {
    TestBed.configureTestingModule({});
    service = TestBed.inject(PersonaNatural);
  });

  it('should be created', () => {
    expect(service).toBeTruthy();
  });
});
