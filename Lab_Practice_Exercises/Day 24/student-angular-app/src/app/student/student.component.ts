import { Component } from '@angular/core';

@Component({
  selector: 'app-student',
  standalone: true,
  imports: [],
  templateUrl: './student.component.html',
  styleUrl: './student.component.css'
})
export class StudentComponent {

  studentId: number = 101;

  studentName: string = 'Rahul Sharma';

  department: string = 'CSE';

  email: string = 'rahul@example.com';

  marks: number = 85;

  result: string = 'Pass';

}
