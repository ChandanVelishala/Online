# Email Setup and Security

## Gmail SMTP Configuration
- Set environment variables:
  - MAIL_USERNAME=healthcaree.1on1@gmail.com
  - MAIL_PASSWORD=<Gmail App Password>
  - MAIL_FROM=healthcaree.1on1@gmail.com
- Gmail settings:
  - Host: smtp.gmail.com
  - Port: 587
  - TLS: Enabled

## SPF, DKIM, DMARC
- Use a custom domain for production; configure DNS:
  - SPF: include your mail provider (e.g., include:_spf.google.com)
  - DKIM: publish selector TXT provided by your provider
  - DMARC: v=DMARC1; p=quarantine; rua=mailto:dmarc@yourdomain
- Gmail-sent messages already pass DKIM/SPF for gmail.com; prefer branded domain.

## Troubleshooting
- Rate limit: 5 emails/hour per recipient
- Retries: Up to 3 attempts with backoff
- Check logs: email_logs table and application logs
- Common errors: credentials, TLS blocked by firewall, template missing

## Auditing
- EmailLog table tracks send status and errors
- PasswordResetAttempt table records all reset requests
