// Shows a readable message for the ?error=... that the server puts on the login URL.
const messages = {
  not_registered: 'This Google account is not registered in the system. Sign in with the e-mail address your institute has on record.',
  not_authorised: 'This account belongs to a staff member who does not have access to this portal. Only students and Admin department staff can sign in.',
  cancelled: 'Sign-in was cancelled. Try again when you are ready.',
  google_failed: 'Google sign-in did not complete. Please try again.',
  unverified_email: 'Google says the e-mail address of this account is not verified, so it cannot be used.',
  no_email: 'Google did not share an e-mail address for this account.',
  oauth_not_configured: 'Google sign-in has not been set up on this server yet. The administrator needs to add the Google client id and secret.',
  too_many_attempts: 'Too many sign-in attempts. Please wait a few minutes and try again.',
};

const code = new URLSearchParams(window.location.search).get('error');
if (code) {
  const box = document.getElementById('login-error');
  box.textContent = Object.prototype.hasOwnProperty.call(messages, code)
    ? messages[code]
    : 'Sign-in failed. Please try again.';
  box.hidden = false;
}
