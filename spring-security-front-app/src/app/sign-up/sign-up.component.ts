import { Component, OnDestroy, OnInit } from '@angular/core';
import { FormBuilder, FormGroup, Validators } from '@angular/forms';
import { ActivatedRoute, Router } from '@angular/router';
import { AuthService, UserService } from '../service';
import { Subject } from 'rxjs';
import { takeUntil } from 'rxjs/operators';

interface DisplayMessage {
  msgType: string;
  msgBody: string;
}

@Component({
  selector: 'app-sign-up',
  templateUrl: './sign-up.component.html',
  styleUrls: ['./sign-up.component.css']
})
export class SignUpComponent implements OnInit {

  title = 'Sign up';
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
  ) {

  }

  ngOnInit() {
    this.route.params
      .pipe(takeUntil(this.ngUnsubscribe))
      .subscribe((params: any) => {
        this.notification = params as DisplayMessage;
      });
    // get return url from route parameters or default to '/'
    this.returnUrl = this.route.snapshot.queryParams['returnUrl'] || '/';
 this.form = this.formBuilder.group({
  email: ['', [Validators.required, Validators.email, Validators.maxLength(254)]],
  username: ['', [Validators.required, Validators.minLength(3), Validators.maxLength(64)]],

  password: ['', [
    Validators.required,
    Validators.minLength(8),
    Validators.maxLength(64),
    Validators.pattern(/^(?=.*[a-z])(?=.*[A-Z])(?=.*\d)(?=.*[^A-Za-z0-9]).{8,64}$/)
  ]],

  confirmPassword: ['', [Validators.required]],

  firstname: ['', [Validators.required, Validators.minLength(2), Validators.maxLength(30)]],
  lastname:  ['', [Validators.required, Validators.minLength(2), Validators.maxLength(30)]],

  address: ['', [Validators.required, Validators.maxLength(128)]],
}, { validators: this.passwordsMatchValidator });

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

    this.authService.signup(this.form.value).subscribe(
     () => {
    this.submitted = false;
    this.router.navigate(['/login'], {
      queryParams: {
        msgType: 'success',
        msgBody: 'Registration successful. Check your email to activate your account before logging in.'
      }
    });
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

  this.notification = { msgType: 'error', msgBody: msg || 'Sign up failed.' };
}

);


  }

  passwordsMatchValidator(group: FormGroup) {
  const p = group.get('password')?.value;
  const cp = group.get('confirmPassword')?.value;
  return p === cp ? null : { passwordsMismatch: true };
}

get email() { return this.form.get('email'); }
get username() { return this.form.get('username'); }
get password() { return this.form.get('password'); }
get confirmPassword() { return this.form.get('confirmPassword'); }
get firstname() { return this.form.get('firstname'); }
get lastname() { return this.form.get('lastname'); }
get address() { return this.form.get('address'); }



}
