import { Component, OnInit } from '@angular/core';
import { Router } from '@angular/router';
import { AuthService } from '../service';
import { UserService } from '../service/user.service';
import { WatchPartyService } from 'src/app/service/watch-party.service';

@Component({
  selector: 'app-header',
  templateUrl:  './header.component.html',
  styleUrls: ['./header.component.css']
})
export class HeaderComponent implements OnInit {

  constructor(
    private userService: UserService,
    private authService: AuthService,
    private router: Router,
    private watchPartyService: WatchPartyService
  ) { }

  ngOnInit() {
  }

  isLoggedIn(): boolean {
    return this.authService.isLoggedIn();
  }

  userName(): string {
    const user = this. userService.currentUser;
    if (user) {
      return user.firstName + ' ' + user.lastName;
    }
    return '';
  }

  logout(): void {
    this.authService.logout();
  }

  onLogoClick(): void {
    if (this.isLoggedIn()) {
      this.router. navigate(['/posts']);
    } else {
      this.router.navigate(['/']);
    }
  }

  createWatchParty() {
    this.watchPartyService.createRoom().subscribe(res => {
      this.router.navigate(['/watch-party', res.roomId]);
    });
  }
}