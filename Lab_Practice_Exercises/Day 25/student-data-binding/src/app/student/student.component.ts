import { Component } from '@angular/core';
import { FormsModule } from '@angular/forms';

@Component({
  selector: 'app-student',
  standalone: true,
  imports: [FormsModule],
  templateUrl: './student.component.html',
  styleUrl: './student.component.css'
})
export class StudentComponent {

  studentId: number = 101;

  studentName: string = 'Rahul Sharma';

  department: string = 'CSE';

  email: string = 'rahul@example.com';

  marks: number = 85;

  isActive: boolean = true;

  collegeName: string = 'ABC University';

  increaseMarks(): void {
    if (this.isActive && this.marks < 100) {
      this.marks++;
    }
  }

  decreaseMarks(): void {
    if (this.isActive && this.marks > 0) {
      this.marks--;
    }
  }

  toggleStatus(): void {
    this.isActive = !this.isActive;
  }

  resetProfile(): void {
    this.studentName = 'Rahul Sharma';
    this.department = 'CSE';
    this.email = 'rahul@example.com';
    this.marks = 85;
    this.isActive = true;
  }
}
