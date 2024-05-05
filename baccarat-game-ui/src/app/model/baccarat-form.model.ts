import { FormControl, FormGroup, Validators } from "@angular/forms";

export class BaccaratForm {
  algorithm!: string;
  numberOfShoes!: number;
  winsToIncrease!: number;
  loosesToStopIncrease!: number;
  winLoosePairsToBreak!: number;
  winBalanceToBreak!: number;
  looseBalanceToBreak!: number;

  constructor(init?: Partial<BaccaratForm>) {
    Object.assign(this, init);
    if (!init) {
      this.resetDefaults();
    }
  }

  resetDefaults() {
    this.algorithm = 'algorithm3';
    this.numberOfShoes = 10;
    this.winsToIncrease = 2;
    this.loosesToStopIncrease = 2;
    this.winLoosePairsToBreak = 10;
    this.winBalanceToBreak = 5000000;
    this.looseBalanceToBreak = -1000000;
  }

  toForm() {
    const form = new FormGroup({
      algorithm: new FormControl(this.algorithm, Validators.required),
      numberOfShoes: new FormControl(this.numberOfShoes, Validators.required),
      winsToIncrease: new FormControl(this.winsToIncrease, Validators.required),
      loosesToStopIncrease: new FormControl(this.loosesToStopIncrease, Validators.required),
      winLoosePairsToBreak: new FormControl(this.winLoosePairsToBreak, Validators.required),
      winBalanceToBreak: new FormControl(this.winBalanceToBreak, Validators.required),
      looseBalanceToBreak: new FormControl(this.looseBalanceToBreak, Validators.required)
    });

    this.setupValidators(form);
    return form;
  }

  toModel(form: FormGroup) {
    const v = form.getRawValue();

    return new BaccaratForm({
      algorithm: v.algorithm,
      numberOfShoes: v.numberOfShoes,
      winsToIncrease: v.winsToIncrease,
      loosesToStopIncrease: v.loosesToStopIncrease,
      winLoosePairsToBreak: v.winLoosePairsToBreak,
      winBalanceToBreak: v.winBalanceToBreak,
      looseBalanceToBreak: v.looseBalanceToBreak
    });
  }

  setupValidators(form: FormGroup) {
    const algorithmControl = form.get('algorithm');
    algorithmControl!.valueChanges.subscribe(algorithm => {
      const isAlgorithm3 = algorithm === 'algorithm3';
      const validators = isAlgorithm3 ? [Validators.required] : [];

      form.get('winsToIncrease')!.setValidators(validators);
      form.get('loosesToStopIncrease')!.setValidators(validators);
      form.get('winLoosePairsToBreak')!.setValidators(validators);
      form.get('winBalanceToBreak')!.setValidators(validators);
      form.get('looseBalanceToBreak')!.setValidators(validators);

      form.get('winsToIncrease')!.updateValueAndValidity();
      form.get('loosesToStopIncrease')!.updateValueAndValidity();
      form.get('winLoosePairsToBreak')!.updateValueAndValidity();
      form.get('winBalanceToBreak')!.updateValueAndValidity();
      form.get('looseBalanceToBreak')!.updateValueAndValidity();
    });
  }
}
