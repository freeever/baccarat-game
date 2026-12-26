export type AmountMapping = {
  id: string;
  name: string;
  amounts: number[];
};

export type MappingLoad = { mappings: AmountMapping[]; warning: string };

export const DEFAULT_MAPPING: AmountMapping = {
  id: 'standard',
  name: 'Standard',
  amounts: [1000, 1500, 2500, 5000, 10000],
};

// At most 10,400 rounds can be dealt, so summing accepted cents stays within safe integer range.
const MAX_AMOUNT_CENTS = Math.floor(Number.MAX_SAFE_INTEGER / 10400);
const STORAGE_KEY = 'baccarat-standalone.amount-mappings.v1';
const decimal = new Intl.NumberFormat('en-US', { maximumFractionDigits: 2 });

function validAmount(cents: number): boolean {
  return Number.isSafeInteger(cents) && cents > 0 && cents <= MAX_AMOUNT_CENTS;
}

export function parseAmount(value: string): number | null {
  const trimmed = value.trim();
  if (!/^(?:\d+(?:\.\d{1,2})?|\.\d{1,2})$/.test(trimmed)) return null;
  const cents = Math.round(Number(trimmed) * 100);
  return validAmount(cents) ? cents : null;
}

export function formatAmount(cents: number): string {
  return decimal.format(cents / 100);
}

export function money(cents: number): string {
  return '$' + formatAmount(cents);
}

function validateMappings(value: unknown): AmountMapping[] {
  if (Array.isArray(value)
    && value.every(mapping => typeof mapping?.id === 'string' && mapping.id
      && typeof mapping.name === 'string' && mapping.name.trim()
      && Array.isArray(mapping.amounts) && mapping.amounts.length > 0
      && mapping.amounts.every(validAmount))
    && value.some(mapping => mapping.id === DEFAULT_MAPPING.id)
    && new Set(value.map(mapping => mapping.id)).size === value.length) {
    return value;
  }
  throw new Error('Invalid amount mappings');
}

export async function loadMappings(): Promise<MappingLoad> {
  let warning = '';
  try {
    const stored = localStorage.getItem(STORAGE_KEY);
    if (stored !== null) {
      return { mappings: validateMappings(JSON.parse(stored)), warning };
    }
  } catch {
    warning = 'Saved mappings could not be loaded. The bundled mappings are available.';
  }

  try {
    const response = await fetch('assets/data/bet-mapping.json');
    if (!response.ok) throw new Error('Could not load bundled amount mappings');
    return { mappings: validateMappings(await response.json()), warning };
  } catch {
    return {
      mappings: [DEFAULT_MAPPING],
      warning: 'Amount mappings could not be loaded. A basic Standard mapping is available.',
    };
  }
}

export function saveMappings(mappings: AmountMapping[]): void {
  localStorage.setItem(STORAGE_KEY, JSON.stringify(mappings));
}
