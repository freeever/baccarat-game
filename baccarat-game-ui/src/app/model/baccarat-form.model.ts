import { FormControl, FormGroup, ValidatorFn, Validators } from "@angular/forms";

export class BaccaratForm {
  algorithm!: string;

  restartPerShoe!: string;
  numberOfShoes!: number;

  /** v3 start */
  winsToIncrease!: number;
  loosesToStopIncrease!: number;
  winLoosePairsToBreak!: number;
  winBalanceToBreak!: number;
  looseBalanceToBreak!: number;
  /** v3 end */

  /** v4 start */
  numLostAmountForNextAmount!: number;
  // loosesToStopIncrease!: number;     Also for V3
  betAmountToBreak!: number;
  amountWhenNotEnoughLooseToCancel!: number;
  profitToStopCurrentShoe!: number;
  looseToStopCurrentShoe!: number;
  /** v4 end */

  /** v6 start */
  initBetAmount!: number;
  incrementalAmount!: number;
  lastShoeOffset!: number;
  maxConsecutiveLostBets!: number;
  lostBetsToCancel!: number;
  /** v6 end */


  constructor(init?: Partial<BaccaratForm>) {
    Object.assign(this, init);
    if (!init) {
      this.resetDefaults();
    }
  }

  resetDefaults() {
    this.algorithm = 'algorithm6';
    this.restartPerShoe = 'false';
    this.numberOfShoes = 10;
    this.winsToIncrease = 3;
    this.loosesToStopIncrease = 3;
    this.winLoosePairsToBreak = 10;
    this.winBalanceToBreak = 5000000;
    this.looseBalanceToBreak = -1000000;

    this.numLostAmountForNextAmount = 2;
    this.betAmountToBreak = 1000;
    this.amountWhenNotEnoughLooseToCancel = 20;
    this.profitToStopCurrentShoe = 100;
    this.looseToStopCurrentShoe = -500;

    this.initBetAmount = 10;
    this.incrementalAmount = 1;
    this.lastShoeOffset = 2;
    this.maxConsecutiveLostBets = 5;
    this.lostBetsToCancel = 3;
  }

  toForm() {
    const form = new FormGroup({
      algorithm: new FormControl(this.algorithm, Validators.required),
      restartPerShoe: new FormControl(this.restartPerShoe, Validators.required),
      numberOfShoes: new FormControl(this.numberOfShoes, Validators.required),

      winsToIncrease: new FormControl(this.winsToIncrease),
      loosesToStopIncrease: new FormControl(this.loosesToStopIncrease),
      winLoosePairsToBreak: new FormControl(this.winLoosePairsToBreak),
      winBalanceToBreak: new FormControl(this.winBalanceToBreak),
      looseBalanceToBreak: new FormControl(this.looseBalanceToBreak),

      numLostAmountForNextAmount: new FormControl(this.numLostAmountForNextAmount),
      betAmountToBreak: new FormControl(this.betAmountToBreak),
      amountWhenNotEnoughLooseToCancel: new FormControl(this.amountWhenNotEnoughLooseToCancel),
      profitToStopCurrentShoe: new FormControl(this.profitToStopCurrentShoe),
      looseToStopCurrentShoe: new FormControl(this.looseToStopCurrentShoe),

      initBetAmount: new FormControl(this.initBetAmount),
      incrementalAmount: new FormControl(this.incrementalAmount),
      lastShoeOffset: new FormControl(this.lastShoeOffset),
      maxConsecutiveLostBets: new FormControl(this.maxConsecutiveLostBets),
      lostBetsToCancel: new FormControl(this.lostBetsToCancel),
    });

    this.setupValidators(form);
    return form;
  }

  toModel(form: FormGroup) {
    const v = form.getRawValue();

    return new BaccaratForm({
      algorithm: v.algorithm,
      restartPerShoe: v.restartPerShoe,
      numberOfShoes: v.numberOfShoes,

      winsToIncrease: v.winsToIncrease,
      loosesToStopIncrease: v.loosesToStopIncrease,
      winLoosePairsToBreak: v.winLoosePairsToBreak,
      winBalanceToBreak: v.winBalanceToBreak,
      looseBalanceToBreak: v.looseBalanceToBreak,

      numLostAmountForNextAmount: v.numLostAmountForNextAmount,
      betAmountToBreak: v.betAmountToBreak,
      amountWhenNotEnoughLooseToCancel: v.amountWhenNotEnoughLooseToCancel,
      profitToStopCurrentShoe: v.profitToStopCurrentShoe,
      looseToStopCurrentShoe: v.looseToStopCurrentShoe,

      initBetAmount: v.initBetAmount,
      incrementalAmount: v.incrementalAmount,
      lastShoeOffset: v.lastShoeOffset,
      maxConsecutiveLostBets: v.maxConsecutiveLostBets,
      lostBetsToCancel: v.lostBetsToCancel
    });
  }

  setupValidators(form: FormGroup) {
    const algorithmControl = form.get('algorithm');

    algorithmControl!.valueChanges.subscribe(algorithm => {
      const isAlgorithm3 = algorithm === 'algorithm3';
      const isAlgorithm4 = algorithm === 'algorithm4';
      const isAlgorithm6 = algorithm === 'algorithm6';
      const validators = isAlgorithm3 || isAlgorithm4 || isAlgorithm6 ? [Validators.required] : [];

      if (isAlgorithm3) {
        this.setValidatorsForV3(form, validators);
      } else if (isAlgorithm4) {
        this.setValidatorsForV4(form, validators);
      } else if (isAlgorithm6) {
        this.setValidatorsForV6(form, validators);
      }
    });
  }

  private setValidatorsForV3(form: FormGroup<any>, validators: ValidatorFn | ValidatorFn[] | null) {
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
  }

  private setValidatorsForV4(form: FormGroup<any>, validators: ValidatorFn | ValidatorFn[] | null) {
    form.get('loosesToStopIncrease')!.setValidators(validators);
    form.get('numLostAmountForNextAmount')!.setValidators(validators);
    form.get('betAmountToBreak')!.setValidators(validators);
    form.get('amountWhenNotEnoughLooseToCancel')!.setValidators(validators);
    form.get('profitToStopCurrentShoe')!.setValidators(validators);
    form.get('looseToStopCurrentShoe')!.setValidators(validators);

    form.get('loosesToStopIncrease')!.updateValueAndValidity();
    form.get('numLostAmountForNextAmount')!.updateValueAndValidity();
    form.get('betAmountToBreak')!.updateValueAndValidity();
    form.get('amountWhenNotEnoughLooseToCancel')!.updateValueAndValidity();
    form.get('profitToStopCurrentShoe')!.updateValueAndValidity();
    form.get('looseToStopCurrentShoe')!.updateValueAndValidity();
  }

  private setValidatorsForV6(form: FormGroup<any>, validators: ValidatorFn | ValidatorFn[] | null) {
    form.get('initBetAmount')!.setValidators(validators);
    form.get('incrementalAmount')!.setValidators(validators);
    form.get('lastShoeOffset')!.setValidators(validators);
    form.get('maxConsecutiveLostBets')!.setValidators(validators);
    form.get('lostBetsToCancel')!.setValidators(validators);

    form.get('initBetAmount')!.updateValueAndValidity();
    form.get('incrementalAmount')!.updateValueAndValidity();
    form.get('lastShoeOffset')!.updateValueAndValidity();
    form.get('maxConsecutiveLostBets')!.updateValueAndValidity();
    form.get('lostBetsToCancel')!.updateValueAndValidity();
  }
}
