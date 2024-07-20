import { FormControl, FormGroup, Validators } from "@angular/forms";

export class BaccaratQueryForm {
  algorithm!: string;

  maxPlayerBalance!: number;
  minPlayerBalance!: number;

  constructor(init?: Partial<BaccaratQueryForm>) {
    Object.assign(this, init);
    if (!init) {
      this.resetDefaults();
    }
  }

  resetDefaults() {
    this.algorithm = 'algorithm6';
    this.maxPlayerBalance = 9999999999;
    this.minPlayerBalance = -9999999999;
  }

  toForm() {
    return new FormGroup({
      algorithm: new FormControl(this.algorithm, Validators.required),
      maxPlayerBalance: new FormControl(this.maxPlayerBalance, Validators.required),
      minPlayerBalance: new FormControl(this.minPlayerBalance, Validators.required)
    });
  }

  toModel(form: FormGroup) {
    const v = form.getRawValue();

    return new BaccaratQueryForm({
      algorithm: v.algorithm,
      maxPlayerBalance: v.maxPlayerBalance,
      minPlayerBalance: v.minPlayerBalance
    });
  }
}
