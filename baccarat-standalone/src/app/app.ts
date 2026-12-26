import { Component, InjectionToken, computed, inject, signal } from '@angular/core';
import {
  DEFAULT_SHOE_COUNT,
  RESULT_COLUMNS_PER_ROW,
  Round,
  SHOE_COUNTS,
  Side,
  dealShoes,
  groupResultRows,
  settle,
} from './baccarat';
import {
  AmountMapping,
  DEFAULT_MAPPING,
  MappingLoad,
  formatAmount,
  money,
  parseAmount,
  saveMappings,
} from './amount-mappings';

type EditorMode = 'View' | 'Edit' | 'Add';
type DraftRow = { id: number; value: string };
type Wager = { index: number; cents: number };

const RESULT_TABS = [
  { id: 'cards', label: 'Card table', side: null },
  { id: 'player', label: 'Player Results', side: 'Player' },
  { id: 'banker', label: 'Banker Results', side: 'Banker' },
] as const;

type ResultTab = (typeof RESULT_TABS)[number]['id'];

export const INITIAL_MAPPINGS = new InjectionToken<MappingLoad>('Initial amount mappings');

@Component({
  selector: 'app-root',
  templateUrl: './app.html',
  styleUrl: './app.css',
})
export class App {
  private readonly initialMappings = inject(INITIAL_MAPPINGS);
  private draftId = 0;

  protected readonly shoeCounts = SHOE_COUNTS;
  protected readonly shoes = signal(DEFAULT_SHOE_COUNT);
  protected readonly side = signal<Side>('Player');
  protected readonly sides: Side[] = ['Player', 'Banker'];
  protected readonly mappings = signal(this.initialMappings.mappings);
  protected readonly mappingId = signal(DEFAULT_MAPPING.id);
  protected readonly mapping = computed(() =>
    this.mappings().find(mapping => mapping.id === this.mappingId()) ?? DEFAULT_MAPPING,
  );
  protected readonly notice = signal(this.initialMappings.warning);

  protected readonly rounds = signal<Round[]>([]);
  protected readonly dealtShoes = signal(0);
  protected readonly showCards = signal(true);
  protected readonly resultTabs = RESULT_TABS;
  protected readonly activeTab = signal<ResultTab>('cards');
  protected readonly resultRows = computed(() => groupResultRows(this.rounds()));
  protected readonly resultColumnsPerRow = RESULT_COLUMNS_PER_ROW;

  private readonly wagers = signal(new Map<number, Wager>());
  protected readonly completed = computed(() => this.wagers().size);
  protected readonly total = computed(() => {
    const rounds = this.rounds();
    const side = this.side();
    let total = 0;
    for (const [id, wager] of this.wagers()) {
      total += settle(rounds[id - 1].winner, side, wager.cents);
    }
    return total;
  });
  protected readonly money = money;

  protected readonly mode = signal<EditorMode>('View');
  protected readonly draftName = signal('');
  protected readonly draftRows = signal<DraftRow[]>([]);
  protected readonly editorError = signal('');

  protected deal(): void {
    const shoes = this.shoes();
    this.wagers.set(new Map());
    this.rounds.set(dealShoes(shoes));
    this.dealtShoes.set(shoes);
  }

  protected reset(): void {
    this.shoes.set(DEFAULT_SHOE_COUNT);
    this.side.set('Player');
    this.mappingId.set(DEFAULT_MAPPING.id);
    this.showCards.set(true);
    this.wagers.set(new Map());
    this.rounds.set([]);
    this.dealtShoes.set(0);
    this.activeTab.set('cards');
  }

  protected navigateTabs(event: KeyboardEvent, index: number, tabList: HTMLElement): void {
    const count = this.resultTabs.length;
    let next: number;
    switch (event.key) {
      case 'ArrowLeft': next = (index + count - 1) % count; break;
      case 'ArrowRight': next = (index + 1) % count; break;
      case 'Home': next = 0; break;
      case 'End': next = count - 1; break;
      default: return;
    }
    event.preventDefault();
    this.activeTab.set(this.resultTabs[next].id);
    tabList.querySelectorAll<HTMLButtonElement>('[role="tab"]')[next].focus();
  }

  protected resultAmount(id: number): string {
    const wager = this.wagers().get(id);
    return wager ? formatAmount(wager.cents) : '—';
  }

  protected selectAmount(id: number, value: string): void {
    if (value === 'previous') return;

    const updated = new Map(this.wagers());
    const index = Number(value);
    const cents = this.mapping().amounts[index];
    if (value === '' || cents === undefined) {
      updated.delete(id);
    } else {
      updated.set(id, { index, cents });
    }
    this.wagers.set(updated);
  }

  protected selectedAmount(id: number): string {
    const wager = this.wagers().get(id);
    if (!wager) return '';
    return this.mapping().amounts[wager.index] === wager.cents ? String(wager.index) : 'previous';
  }

  protected previousAmount(id: number): string {
    return money(this.wagers().get(id)?.cents ?? 0);
  }

  protected openEditor(mode: EditorMode, dialog: HTMLDialogElement): void {
    const mapping = this.mapping();
    this.mode.set(mode);
    this.draftName.set(mode === 'Add' ? '' : mapping.name);
    this.draftRows.set(mode === 'Add'
      ? [this.createDraftRow()]
      : mapping.amounts.map(cents => this.createDraftRow(String(cents / 100))));
    this.editorError.set('');
    dialog.showModal();
  }

  protected updateDraft(id: number, value: string): void {
    this.draftRows.update(rows => rows.map(row => row.id === id ? { id, value } : row));
  }

  protected insertDraft(index: number): void {
    this.draftRows.update(rows => [
      ...rows.slice(0, index),
      this.createDraftRow(),
      ...rows.slice(index),
    ]);
  }

  protected deleteDraft(id: number): void {
    this.draftRows.update(rows => rows.filter(row => row.id !== id));
  }

  protected commitMapping(event: Event, dialog: HTMLDialogElement): void {
    event.preventDefault();
    if (this.mode() === 'View') return;

    const name = this.draftName().trim();
    if (!name) {
      this.editorError.set('Enter a mapping name.');
      return;
    }

    const amounts: number[] = [];
    for (const [index, row] of this.draftRows().entries()) {
      const amount = parseAmount(row.value);
      if (amount === null) {
        this.editorError.set(`Enter a positive amount with up to two decimal places on row ${index + 1}.`);
        return;
      }
      amounts.push(amount);
    }
    if (!amounts.length) {
      this.editorError.set('Add at least one amount.');
      return;
    }

    const adding = this.mode() === 'Add';
    const mapping: AmountMapping = {
      id: adding ? `mapping-${this.mappings().length}` : this.mapping().id,
      name,
      amounts,
    };
    const mappings = adding
      ? [...this.mappings(), mapping]
      : this.mappings().map(existing => existing.id === mapping.id ? mapping : existing);
    try {
      saveMappings(mappings);
    } catch {
      this.editorError.set('The browser could not save this mapping. Check local storage and try again.');
      return;
    }

    this.notice.set('');
    this.mappings.set(mappings);
    this.mappingId.set(mapping.id);
    dialog.close();
  }

  private createDraftRow(value = ''): DraftRow {
    return { id: ++this.draftId, value };
  }
}
