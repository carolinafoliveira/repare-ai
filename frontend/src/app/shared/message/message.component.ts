import { Component, Input } from '@angular/core';
import { NgModel } from '@angular/forms';

@Component({
  selector: 'app-message',
  imports: [],
  templateUrl: './message.component.html',
  styleUrl: './message.component.css'
})
export class MessageComponent {
  @Input({ required: true }) control!: NgModel;
  @Input({ required: true }) error!: string;
  @Input({ required: true }) text!: string;

  hasError(): boolean {
    return this.control.hasError(this.error) && this.control.touched === true;
  }
}
