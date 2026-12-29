import {
  Component,
  Input,
  OnChanges,
  OnInit,
  DoCheck,
  AfterContentInit,
  AfterContentChecked,
  AfterViewInit,
  AfterViewChecked,
  OnDestroy,
  SimpleChanges
} from '@angular/core';

interface Student {
  id: number;
  name: string;
  department: string;
  marks: number;
}

@Component({
  selector: 'app-student',
  standalone: true,
  imports: [],
  templateUrl: './student.component.html',
  styleUrl: './student.component.css'
})
export class StudentComponent implements
  OnChanges,
  OnInit,
  DoCheck,
  AfterContentInit,
  AfterContentChecked,
  AfterViewInit,
  AfterViewChecked,
  OnDestroy {

  @Input() department: string = 'All';

  students: Student[] = [];

  private timer: ReturnType<typeof setInterval> | undefined;


  // 1. Detect input property changes

  ngOnChanges(changes: SimpleChanges): void {

    console.log('ngOnChanges() executed');

    if (changes['department']) {

      console.log(
        'Previous Department:',
        changes['department'].previousValue
      );

      console.log(
        'Current Department:',
        changes['department'].currentValue
      );

    }
  }


  // 2. Initialize and load student records

  ngOnInit(): void {

    console.log('ngOnInit() executed');

    this.students = [

      {
        id: 101,
        name: 'Rahul Sharma',
        department: 'CSE',
        marks: 85
      },

      {
        id: 102,
        name: 'Priya Reddy',
        department: 'AI & DS',
        marks: 92
      },

      {
        id: 103,
        name: 'Arjun Kumar',
        department: 'ECE',
        marks: 76
      },

      {
        id: 104,
        name: 'Sneha Rao',
        department: 'IT',
        marks: 35
      }

    ];

    console.log(
      'Student records loaded:',
      this.students.length
    );

    this.timer = setInterval(() => {

      console.log('Student component timer is running');

    }, 3000);

  }


  // 3. Detect component checks

  ngDoCheck(): void {

    console.log('ngDoCheck() executed');

  }


  // 4. Initialize projected content

  ngAfterContentInit(): void {

    console.log('ngAfterContentInit() executed');

  }


  // 5. Check projected content

  ngAfterContentChecked(): void {

    console.log('ngAfterContentChecked() executed');

  }


  // 6. Initialize component view

  ngAfterViewInit(): void {

    console.log('ngAfterViewInit() executed');

  }


  // 7. Check component view

  ngAfterViewChecked(): void {

    console.log('ngAfterViewChecked() executed');

  }


  // 8. Cleanup before component destruction

  ngOnDestroy(): void {

    console.log('ngOnDestroy() executed');

    if (this.timer !== undefined) {

      clearInterval(this.timer);

      this.timer = undefined;

    }

    console.log('Timer stopped successfully');

    console.log('Student component cleanup completed');

  }


  get filteredStudents(): Student[] {

    if (this.department === 'All') {

      return this.students;

    }

    return this.students.filter(
      student => student.department === this.department
    );

  }

}
