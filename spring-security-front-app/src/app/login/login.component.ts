import {Component, OnDestroy, OnInit} from '@angular/core';
import {FormBuilder, FormGroup, Validators} from '@angular/forms';
import {ActivatedRoute, Router} from '@angular/router';
import {AuthService, UserService} from '../service';
import {Subject} from 'rxjs';
import {takeUntil} from 'rxjs/operators';

interface DisplayMessage {
  msgType: string;
  msgBody: string;
}

@Component({
  selector: 'app-login',
  templateUrl: './login.component.html',
  styleUrls: ['./login.component.css']
})
export class LoginComponent implements OnInit {
  title = 'Login';
  form!: FormGroup;

  /**
   * Boolean used in telling the UI
   * that the form has been submitted
   * and is awaiting a response
   */
  submitted = false;

   /**
   * Notification message from received
   * form request or router
   */
    notification!: DisplayMessage;

    returnUrl!: string;
    private ngUnsubscribe: Subject<void> = new Subject<void>();


  constructor(
    private userService: UserService,
    private authService: AuthService,
    private router: Router,
    private route: ActivatedRoute,
    private formBuilder: FormBuilder
  ) { }

  ngOnInit() {
    this.route.params
      .pipe(takeUntil(this.ngUnsubscribe))
      .subscribe((params: any) => {
        this.notification = params as DisplayMessage;
      });
    // get return url from route parameters or default to '/'
    this.returnUrl = this.route.snapshot.queryParams['returnUrl'] || '/posts';
    this.form = this.formBuilder.group({
    email: ['', Validators.compose([Validators.required, Validators.email, Validators.maxLength(254)])],
    password: ['', Validators.compose([Validators.required, Validators.minLength(8), Validators.maxLength(64)])],
});

  }

  ngOnDestroy() {
    this.ngUnsubscribe.next();
    this.ngUnsubscribe.complete();
  }

  onSubmit() {
    /**
     * Innocent until proven guilty
     */
    
    this.notification;
    this.submitted = true;

    this.authService.login(this.form.value).subscribe(
  () => {
    this.userService.getMyInfo().subscribe();
    this.router.navigate([this.returnUrl]);
  },
 (error) => {
  this.submitted = false;

  const msg = error?.error?.message;
  const errors = error?.error?.errors;

  if (errors && typeof errors === 'object') {
    const lines = Object.keys(errors).map(k => `${k}: ${errors[k]}`);
    this.notification = { msgType: 'error', msgBody: lines.join('\n') };
    return;
  }

  this.notification = { msgType: 'error', msgBody: msg || 'Login failed.' };
}

);

  }

  get email() { return this.form.get('email'); }
  get password() { return this.form.get('password'); }


}
