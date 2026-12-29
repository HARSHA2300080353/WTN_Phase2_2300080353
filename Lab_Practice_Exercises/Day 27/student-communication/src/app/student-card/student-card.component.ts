import {
  Component,
  Input,
  Output,
  EventEmitter
} from '@angular/core';

import { Student } from '../student';

@Component({
  selector: 'app-student-card',
  standalone: true,
  imports: [],
  templateUrl: './student-card.component.html',
  styleUrl: './student-card.component.css'
})
export class StudentCardComponent {

  @Input() student!: Student;

  @Output() studentSelected =
    new EventEmitter<Student>();

  selectStudent(): void {
    this.studentSelected.emit(this.student);
  }
}
