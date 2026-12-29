import { Component } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';

interface Student {
  id: number;
  name: string;
  email: string;
  department: string;
  marks: number;
  admissionDate: string;
  fees: number;
}

@Component({
  selector: 'app-student-list',
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: './student-list.component.html',
  styleUrl: './student-list.component.css'
})
export class StudentListComponent {

  selectedDepartment: string = 'All';

  departments: string[] = [
    'All',
    'CSE',
    'AI & DS',
    'ECE',
    'IT',
    'EEE'
  ];

  students: Student[] = [

    {
      id: 101,
      name: 'Rahul Sharma',
      email: 'RAHUL@EXAMPLE.COM',
      department: 'CSE',
      marks: 85.567,
      admissionDate: '2026-07-10',
      fees: 45000
    },

    {
      id: 102,
      name: 'Priya Reddy',
      email: 'PRIYA@EXAMPLE.COM',
      department: 'AI & DS',
      marks: 92.345,
      admissionDate: '2026-07-12',
      fees: 50000
    },

    {
      id: 103,
      name: 'Arjun Kumar',
      email: 'ARJUN@EXAMPLE.COM',
      department: 'ECE',
      marks: 76.789,
      admissionDate: '2026-07-15',
      fees: 40000
    },

    {
      id: 104,
      name: 'Sneha Rao',
      email: 'SNEHA@EXAMPLE.COM',
      department: 'IT',
      marks: 35.456,
      admissionDate: '2026-07-18',
      fees: 42000
    },

    {
      id: 105,
      name: 'Kiran Patel',
      email: 'KIRAN@EXAMPLE.COM',
      department: 'CSE',
      marks: 88.234,
      admissionDate: '2026-07-20',
      fees: 45000
    }

  ];

  get filteredStudents(): Student[] {

    if (this.selectedDepartment === 'All') {
      return this.students;
    }

    return this.students.filter(
      student =>
        student.department === this.selectedDepartment
    );
  }

  get passedStudents(): number {
    return this.filteredStudents.filter(
      student => student.marks >= 40
    ).length;
  }

  get failedStudents(): number {
    return this.filteredStudents.filter(
      student => student.marks < 40
    ).length;
  }

  resetFilter(): void {
    this.selectedDepartment = 'All';
  }
}
