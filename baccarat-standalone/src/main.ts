import { bootstrapApplication } from '@angular/platform-browser';
import { loadMappings } from './app/amount-mappings';
import { App, INITIAL_MAPPINGS } from './app/app';

void loadMappings()
  .then(mappings => bootstrapApplication(App, {
    providers: [{ provide: INITIAL_MAPPINGS, useValue: mappings }],
  }))
  .catch(error => console.error(error));
