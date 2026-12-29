import { Component } from '@angular/core';

import { ChildComponent } from '../child/child.component';

import { StudentCardComponent }
  from '../student-card/student-card.component';

import { Student } from '../student';

@Component({
  selector: 'app-parent',
  standalone: true,
  imports: [
    ChildComponent,
    StudentCardComponent
  ],
  templateUrl: './parent.component.html',
  styleUrl: './parent.component.css'
})
export class ParentComponent {

  firstStudent: Student = {
    id: 101,
    name: 'Rahul Sharma',
    department: 'CSE',
    email: 'rahul@example.com',
    marks: 85
  };

  students: Student[] = [

    this.firstStudent,

    {
      id: 102,
      name: 'Priya Reddy',
      department: 'AI & DS',
      email: 'priya@example.com',
      marks: 92
    },

    {
      id: 103,
      name: 'Arjun Kumar',
      department: 'ECE',
      email: 'arjun@example.com',
      marks: 76
    },

    {
      id: 104,
      name: 'Sneha Rao',
      department: 'IT',
      email: 'sneha@example.com',
      marks: 35
    }

  ];

  selectedStudent: Student | null = null;

  selectionSource: string = '';

  receiveStudent(
    student: Student,
    source: string
  ): void {

    this.selectedStudent = student;

    this.selectionSource = source;

  }

  clearSelection(): void {

    this.selectedStudent = null;

    this.selectionSource = '';

  }
}
