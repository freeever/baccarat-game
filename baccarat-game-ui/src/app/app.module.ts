import { NgModule } from '@angular/core';
import { BrowserModule } from '@angular/platform-browser';
import { MatTableModule } from '@angular/material/table';
import { MatToolbarModule } from '@angular/material/toolbar';
import { MatButtonModule } from '@angular/material/button';
import { MatIconModule } from '@angular/material/icon';
import { MatMenuModule } from '@angular/material/menu';
import { MatTabsModule } from '@angular/material/tabs';
import { MatExpansionModule } from '@angular/material/expansion';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatSelectModule } from '@angular/material/select';
import { MatInputModule } from '@angular/material/input';
import { MatDialogModule } from '@angular/material/dialog';

import { AppRoutingModule } from './app-routing.module';
import { AppComponent } from './app.component';
import { BrowserAnimationsModule } from '@angular/platform-browser/animations';
import { BaccaratGameComponent } from './components/baccarat-game/baccarat-game.component';
import { HttpClientModule } from '@angular/common/http';
import { NavbarComponent } from './components/navbar/navbar.component';
import { BetResultComponent } from './components/bet-result/bet-result.component';
import { CardDetailsComponent } from './components/card-details/card-details.component';
import { BetSummaryComponent } from './components/bet-summary/bet-summary.component';
import { ReactiveFormsModule } from '@angular/forms';
import { BaccaratFormComponent } from './components/baccarat-form/baccarat-form.component';
import { HomeComponent } from './components/home/home.component';
import { BaccaratHistoryComponent } from './components/baccarat-history/baccarat-history.component';
import { ConfirmDialogComponent } from './components/confirm-dialog/confirm-dialog.component';

@NgModule({
  declarations: [
    AppComponent,
    BaccaratGameComponent,
    NavbarComponent,
    BetResultComponent,
    CardDetailsComponent,
    BetSummaryComponent,
    BaccaratFormComponent,
    HomeComponent,
    BaccaratHistoryComponent,
    ConfirmDialogComponent
  ],
  imports: [
    BrowserModule,
    BrowserAnimationsModule,
    ReactiveFormsModule,
    MatFormFieldModule,
    MatSelectModule,
    MatInputModule,
    MatTableModule,
    MatToolbarModule,
    MatButtonModule,
    MatIconModule,
    MatMenuModule,
    MatTabsModule,
    MatExpansionModule,
    MatDialogModule,
    HttpClientModule,
    AppRoutingModule,
  ],
  providers: [],
  bootstrap: [AppComponent]
})
export class AppModule { }
