package com.yourapp.infrastructure.external.email.templates

import com.yourapp.infrastructure.external.email.EmailTemplate

/**
 * Reset Password Email Template
 * Sent when users request a password reset
 */
data class ResetPasswordEmailTemplate(
    val userName: String,
    val resetLink: String,
    val expirationMinutes: Int = 60,
    val appName: String = "MyApp",
    val appUrl: String = "https://myapp.com",
    val supportEmail: String = "support@myapp.com"
) : EmailTemplate {

    override fun render(): String {
        return """
            <!DOCTYPE html>
            <html lang="en">
            <head>
                <meta charset="UTF-8">
                <meta name="viewport" content="width=device-width, initial-scale=1.0">
                <title>Reset Your Password - $appName</title>
                <style>
                    body {
                        font-family: 'Segoe UI', Tahoma, Geneva, Verdana, sans-serif;
                        line-height: 1.6;
                        color: #333;
                        max-width: 600px;
                        margin: 0 auto;
                        padding: 20px;
                        background-color: #f4f4f4;
                    }
                    .container {
                        background-color: #ffffff;
                        border-radius: 10px;
                        padding: 40px;
                        box-shadow: 0 2px 10px rgba(0,0,0,0.1);
                    }
                    .header {
                        text-align: center;
                        margin-bottom: 30px;
                    }
                    .logo {
                        font-size: 32px;
                        font-weight: bold;
                        color: #4A90E2;
                        margin-bottom: 10px;
                    }
                    .icon {
                        font-size: 48px;
                        margin-bottom: 20px;
                    }
                    h1 {
                        color: #2c3e50;
                        font-size: 28px;
                        margin-bottom: 20px;
                    }
                    p {
                        margin-bottom: 15px;
                        color: #555;
                    }
                    .button {
                        display: inline-block;
                        padding: 15px 30px;
                        background-color: #4A90E2;
                        color: #ffffff !important;
                        text-decoration: none;
                        border-radius: 5px;
                        margin: 20px 0;
                        font-weight: bold;
                        text-align: center;
                    }
                    .button:hover {
                        background-color: #357ABD;
                    }
                    .warning-box {
                        background-color: #fff3cd;
                        border-left: 4px solid #ffc107;
                        padding: 15px;
                        margin: 20px 0;
                        border-radius: 4px;
                    }
                    .warning-box p {
                        margin: 0;
                        color: #856404;
                    }
                    .info-box {
                        background-color: #d1ecf1;
                        border-left: 4px solid #17a2b8;
                        padding: 15px;
                        margin: 20px 0;
                        border-radius: 4px;
                    }
                    .info-box p {
                        margin: 0;
                        color: #0c5460;
                    }
                    .security-tips {
                        background-color: #f8f9fa;
                        border-radius: 5px;
                        padding: 20px;
                        margin: 20px 0;
                    }
                    .security-tips h3 {
                        margin-top: 0;
                        color: #2c3e50;
                        font-size: 18px;
                    }
                    .security-tips ul {
                        margin: 10px 0;
                        padding-left: 20px;
                    }
                    .security-tips li {
                        margin-bottom: 8px;
                        color: #555;
                    }
                    .footer {
                        text-align: center;
                        margin-top: 30px;
                        padding-top: 20px;
                        border-top: 1px solid #e0e0e0;
                        color: #888;
                        font-size: 14px;
                    }
                    .footer a {
                        color: #4A90E2;
                        text-decoration: none;
                    }
                    .link-text {
                        word-break: break-all;
                        font-size: 12px;
                        color: #666;
                        background-color: #f8f9fa;
                        padding: 10px;
                        border-radius: 4px;
                        margin: 10px 0;
                    }
                </style>
            </head>
            <body>
                <div class="container">
                    <div class="header">
                        <div class="logo">$appName</div>
                        <div class="icon">🔐</div>
                    </div>
                    
                    <h1>Password Reset Request</h1>
                    
                    <p>Hi $userName,</p>
                    
                    <p>We received a request to reset the password for your $appName account. If you made this request, click the button below to reset your password:</p>
                    
                    <div style="text-align: center;">
                        <a href="$resetLink" class="button">Reset Password</a>
                    </div>
                    
                    <div class="info-box">
                        <p><strong>⏱️ This link will expire in $expirationMinutes minutes</strong></p>
                    </div>
                    
                    <p style="font-size: 14px; color: #888;">
                        If the button doesn't work, copy and paste this link into your browser:
                    </p>
                    <div class="link-text">$resetLink</div>
                    
                    <div class="warning-box">
                        <p><strong>⚠️ Didn't request a password reset?</strong></p>
                        <p>If you didn't make this request, you can safely ignore this email. Your password will remain unchanged, and your account is secure.</p>
                    </div>
                    
                    <div class="security-tips">
                        <h3>🛡️ Security Tips:</h3>
                        <ul>
                            <li>Never share your password with anyone</li>
                            <li>Use a strong, unique password for your account</li>
                            <li>Enable two-factor authentication if available</li>
                            <li>Don't use the same password across multiple sites</li>
                        </ul>
                    </div>
                    
                    <p>If you're having trouble resetting your password or have any concerns about your account security, please contact us immediately at 
                    <a href="mailto:$supportEmail" style="color: #4A90E2;">$supportEmail</a>.</p>
                    
                    <p style="margin-top: 30px;">
                        Best regards,<br>
                        <strong>The $appName Security Team</strong>
                    </p>
                    
                    <div class="footer">
                        <p>
                            This is an automated security email from $appName.<br>
                            <a href="$appUrl">Visit our website</a> | 
                            <a href="$appUrl/contact">Contact Us</a> | 
                            <a href="$appUrl/security">Security Center</a>
                        </p>
                        <p>© ${java.time.Year.now().value} $appName. All rights reserved.</p>
                    </div>
                </div>
            </body>
            </html>
        """.trimIndent()
    }
}

/**
 * Simple text version for email clients that don't support HTML
 */
fun ResetPasswordEmailTemplate.renderPlainText(): String {
    return """
        Password Reset Request - $appName
        
        Hi $userName,
        
        We received a request to reset the password for your $appName account.
        
        To reset your password, please visit this link:
        $resetLink
        
        This link will expire in $expirationMinutes minutes.
        
        DIDN'T REQUEST A PASSWORD RESET?
        If you didn't make this request, you can safely ignore this email. Your password will remain unchanged.
        
        SECURITY TIPS:
        - Never share your password with anyone
        - Use a strong, unique password for your account
        - Enable two-factor authentication if available
        
        If you need help, contact us at $supportEmail
        
        Best regards,
        The $appName Security Team
        
        © ${java.time.Year.now().value} $appName. All rights reserved.
    """.trimIndent()
}