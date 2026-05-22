import { Component } from '@angular/core';
import { RouterOutlet } from '@angular/router';
import { Navbar } from './layout/navbar/navbar';
import { Footer } from './layout/footer/footer';
import { Toast } from './layout/toast/toast';

@Component({
  selector: 'app-root',
  imports: [RouterOutlet, Navbar, Footer,Toast],
  templateUrl: './app.html',
  styleUrl: './app.css'
})
export class App {
  title = 'mystage-frontend';
}
