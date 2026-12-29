import {
  Component,
  Input,
  Output,
  EventEmitter
} from '@angular/core';

import { Student } from '../student';

@Component({
  selector: 'app-child',
  standalone: true,
  imports: [],
  templateUrl: './child.component.html',
  styleUrl: './child.component.css'
})
export class ChildComponent {

  @Input() student!: Student;

  @Output() studentSelected =
    new EventEmitter<Student>();

  selectStudent(): void {

    this.studentSelected.emit(this.student);

  }
}
