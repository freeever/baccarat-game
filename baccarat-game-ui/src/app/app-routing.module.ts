import { NgModule } from '@angular/core';
import { RouterModule, Routes } from '@angular/router';
import { BaccaratGameComponent } from './components/baccarat-game/baccarat-game.component';
import { HomeComponent } from './components/home/home.component';
import { BaccaratHistoryComponent } from './components/baccarat-history/baccarat-history.component';

type PathMatch = 'full' | 'prefix' | undefined;

const routes: Routes = [
  { path: 'home', component: HomeComponent },
  { path: 'baccarat', component: BaccaratGameComponent },
  { path: 'baccarat-history', component: BaccaratHistoryComponent },
  { path: '', redirectTo: '/home', pathMatch: 'full' },
  { path: '**', redirectTo: '' }
];

@NgModule({
  imports: [RouterModule.forRoot(routes)],
  exports: [RouterModule]
})
export class AppRoutingModule { }
