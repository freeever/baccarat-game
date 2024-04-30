import { NgModule } from '@angular/core';
import { RouterModule, Routes } from '@angular/router';
import { BaccaratGameComponent } from './components/baccarat-game/baccarat-game.component';
import { MyTestComponent } from './components/my-test/my-test.component';

type PathMatch = 'full' | 'prefix' | undefined;

const routes: Routes = [
  { path: 'baccarat', component: BaccaratGameComponent },
  { path: 'mytest', component: MyTestComponent },
  { path: '', redirectTo: '/baccarat', pathMatch: 'full' },
  { path: '**', redirectTo: '/baccarat' }
];

@NgModule({
  imports: [RouterModule.forRoot(routes)],
  exports: [RouterModule]
})
export class AppRoutingModule { }
