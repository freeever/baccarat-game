import { Component } from '@angular/core';

interface Person {
  gender: string;
  name: string;
}

@Component({
  selector: 'app-my-test',
  templateUrl: './my-test.component.html',
  styleUrls: ['./my-test.component.css']
})
export class MyTestComponent {

  people: Person[] = [
    { gender: 'Male', name: 'John' },
    { gender: 'Male', name: 'Bob' },
    { gender: 'Female', name: 'Jane' },
    { gender: 'Female', name: 'Alice' },
    { gender: 'Male', name: 'Tom' },
    { gender: 'Male', name: 'John' },
    { gender: 'Male', name: 'Bob' },
    { gender: 'Female', name: 'Jane' },
    { gender: 'Female', name: 'Alice' },
    { gender: 'Male', name: 'Tom' },
    { gender: 'Male', name: 'John' },
    { gender: 'Male', name: 'Bob' },
    { gender: 'Female', name: 'Jane' },
    { gender: 'Female', name: 'Alice' },
    { gender: 'Male', name: 'John' },
    { gender: 'Male', name: 'Bob' },
    { gender: 'Female', name: 'Jane' },
    { gender: 'Female', name: 'Alice' },
    { gender: 'Male', name: 'Tom' },
    { gender: 'Male', name: 'John' },
    { gender: 'Male', name: 'Bob' },
    { gender: 'Female', name: 'Jane' },
    { gender: 'Female', name: 'Alice' },
    { gender: 'Male', name: 'Tom' },
    { gender: 'Male', name: 'John' },
    { gender: 'Male', name: 'Bob' },
    { gender: 'Female', name: 'Jane' },
    { gender: 'Female', name: 'Alice' },
    { gender: 'Male', name: 'Tom' },
    { gender: 'Male', name: 'John' },
    { gender: 'Male', name: 'Bob' },
    { gender: 'Female', name: 'Jane' },
    { gender: 'Female', name: 'Alice' },
    { gender: 'Male', name: 'Tom' },
    { gender: 'Male', name: 'John' },
    { gender: 'Male', name: 'Bob' },
    { gender: 'Female', name: 'Jane' },
    { gender: 'Female', name: 'Alice' },
    { gender: 'Male', name: 'Tom' },
    { gender: 'Male', name: 'John' },
    { gender: 'Male', name: 'Bob' },
    { gender: 'Female', name: 'Jane' },
    { gender: 'Female', name: 'Alice' },
    { gender: 'Male', name: 'Tom' },
    { gender: 'Male', name: 'John' },
    { gender: 'Male', name: 'Bob' },
    { gender: 'Female', name: 'Jane' },
    { gender: 'Female', name: 'Alice' },
    { gender: 'Male', name: 'Tom' },
    { gender: 'Male', name: 'John' },
    { gender: 'Male', name: 'Bob' },
    { gender: 'Female', name: 'Jane' },
    { gender: 'Female', name: 'Alice' },
    { gender: 'Male', name: 'Tom' },
    { gender: 'Male', name: 'John' },
    { gender: 'Male', name: 'Bob' },
    { gender: 'Female', name: 'Jane' },
    { gender: 'Female', name: 'Alice' },
    { gender: 'Male', name: 'Tom' },
    { gender: 'Male', name: 'John' },
    { gender: 'Male', name: 'Bob' },
    { gender: 'Female', name: 'Jane' },
    { gender: 'Female', name: 'Alice' },
    { gender: 'Male', name: 'Tom' },
    { gender: 'Male', name: 'John' },
    { gender: 'Male', name: 'Bob' },
    { gender: 'Female', name: 'Jane' },
    { gender: 'Female', name: 'Alice' },
    { gender: 'Male', name: 'Tom' },
    { gender: 'Male', name: 'John' },
    { gender: 'Male', name: 'Bob' },
    { gender: 'Female', name: 'Jane' },
    { gender: 'Female', name: 'Alice' },
    { gender: 'Male', name: 'Tom' },
    { gender: 'Male', name: 'John' },
    { gender: 'Male', name: 'Bob' },
    { gender: 'Female', name: 'Jane' },
    { gender: 'Female', name: 'Alice' },
    { gender: 'Male', name: 'Tom' },
    { gender: 'Male', name: 'John' },
    { gender: 'Male', name: 'Bob' },
    { gender: 'Female', name: 'Jane' },
    { gender: 'Female', name: 'Alice' },
    { gender: 'Male', name: 'Tom' },
    { gender: 'Male', name: 'Tom' },
    { gender: 'Female', name: 'Lisa' }
  ];

  columns: { gender: string, names: string[] }[] = [];

  constructor() {
    this.organizeData();
  }

  organizeData(): void {
    let lastGender: string | null = null;

    for (const person of this.people) {
      if (lastGender !== person.gender) {
        // Create a new column if the gender changes or is the first person
        this.columns.push({ gender: person.gender, names: [person.name] });
        lastGender = person.gender;
      } else {
        // Add to the latest column
        this.columns[this.columns.length - 1].names.push(person.name);
      }
    }
  }
}
