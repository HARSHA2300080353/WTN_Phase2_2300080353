import { Component } from '@angular/core';

import { StudentComponent } from './student/student.component';

@Component({
  selector: 'app-root',
  standalone: true,
  imports: [StudentComponent],
  templateUrl: './app.component.html',
  styleUrl: './app.component.css'
})
export class AppComponent {

  selectedDepartment: string = 'All';

  showStudent: boolean = true;

  changeDepartment(department: string): void {

    this.selectedDepartment = department;

  }

  toggleComponent(): void {

    this.showStudent = !this.showStudent;

  }

}
