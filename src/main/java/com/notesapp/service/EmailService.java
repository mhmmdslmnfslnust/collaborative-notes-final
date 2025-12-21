package com.notesapp.service;

import javax.mail.*;
import javax.mail.internet.*;
import java.util.Properties;

public class EmailService {
    private static EmailService instance;
    
    // Email configuration - Update these with your email provider settings
    private static final String SMTP_HOST = "smtp.gmail.com"; // For Gmail
    private static final String SMTP_PORT = "587";
    private static final String SENDER_EMAIL = "your-app-email@gmail.com"; // Update this for deployment
    private static final String SENDER_PASSWORD = "your-app-password"; // Update this (use App Password for Gmail)
    private static final String APP_NAME = "Collaborative Notes App";
    
    private final Properties properties;
    
    private EmailService() {
        properties = new Properties();
        properties.put("mail.smtp.host", SMTP_HOST);
        properties.put("mail.smtp.port", SMTP_PORT);
        properties.put("mail.smtp.auth", "true");
        properties.put("mail.smtp.starttls.enable", "true");
    }
    
    public static synchronized EmailService getInstance() {
        if (instance == null) {
            instance = new EmailService();
        }
        return instance;
    }
    
    /**
     * Send a collaboration invitation email
     * @param recipientEmail Email address of the recipient
     * @param senderUsername Username of the person sending the invitation
     * @param noteTitle Title of the note being shared
     * @param invitationId ID of the invitation (for accept/reject links)
     * @return true if email was sent successfully, false otherwise
     */
    public boolean sendInvitationEmail(String recipientEmail, String senderUsername, 
                                      String noteTitle, String invitationId) {
        try {
            Session session = Session.getInstance(properties, new Authenticator() {
                protected PasswordAuthentication getPasswordAuthentication() {
                    return new PasswordAuthentication(SENDER_EMAIL, SENDER_PASSWORD);
                }
            });
            
            Message message = new MimeMessage(session);
            message.setFrom(new InternetAddress(SENDER_EMAIL, APP_NAME));
            message.setRecipients(Message.RecipientType.TO, InternetAddress.parse(recipientEmail));
            message.setSubject("Collaboration Invitation from " + senderUsername);
            
            String htmlContent = buildInvitationEmailHTML(senderUsername, noteTitle, invitationId);
            message.setContent(htmlContent, "text/html; charset=utf-8");
            
            Transport.send(message);
            System.out.println("Invitation email sent successfully to: " + recipientEmail);
            return true;
            
        } catch (Exception e) {
            System.err.println("Failed to send invitation email: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }
    
    private String buildInvitationEmailHTML(String senderUsername, String noteTitle, String invitationId) {
        return String.format(
            """
            <!DOCTYPE html>
            <html>
            <head>
                <style>
                    body { font-family: Arial, sans-serif; line-height: 1.6; color: #333; }
                    .container { max-width: 600px; margin: 0 auto; padding: 20px; }
                    .header { background: #4CAF50; color: white; padding: 20px; text-align: center; border-radius: 5px 5px 0 0; }
                    .content { background: #f9f9f9; padding: 30px; border: 1px solid #ddd; }
                    .note-title { font-size: 18px; font-weight: bold; color: #4CAF50; margin: 15px 0; }
                    .button { display: inline-block; padding: 12px 30px; margin: 10px 5px; text-decoration: none; border-radius: 5px; font-weight: bold; }
                    .accept { background: #4CAF50; color: white; }
                    .reject { background: #f44336; color: white; }
                    .footer { text-align: center; margin-top: 20px; font-size: 12px; color: #666; }
                    .info { background: #e3f2fd; padding: 15px; border-left: 4px solid #2196F3; margin: 20px 0; }
                </style>
            </head>
            <body>
                <div class="container">
                    <div class="header">
                        <h1>%s</h1>
                    </div>
                    <div class="content">
                        <h2>You've been invited to collaborate!</h2>
                        <p>Hello,</p>
                        <p><strong>%s</strong> has invited you to collaborate on their note:</p>
                        <div class="note-title">📝 %s</div>
                        
                        <div class="info">
                            <strong>What does this mean?</strong><br>
                            If you accept this invitation, you'll be able to view and edit this note in the %s.
                        </div>
                        
                        <p>To respond to this invitation, please open the %s and check your "Invitations" section in the dashboard.</p>
                        
                        <p style="margin-top: 30px;">
                            <strong>Invitation ID:</strong> <code>%s</code>
                        </p>
                        
                        <div class="footer">
                            <p>This is an automated email from %s. Please do not reply to this email.</p>
                            <p>If you didn't expect this invitation, you can safely ignore this email.</p>
                        </div>
                    </div>
                </div>
            </body>
            </html>
            """,
            APP_NAME,
            senderUsername,
            noteTitle,
            APP_NAME,
            APP_NAME,
            invitationId,
            APP_NAME
        );
    }
    
    /**
     * Test email configuration
     * @return true if configuration is valid and can send emails
     */
    public boolean testEmailConfiguration() {
        try {
            Session session = Session.getInstance(properties, new Authenticator() {
                protected PasswordAuthentication getPasswordAuthentication() {
                    return new PasswordAuthentication(SENDER_EMAIL, SENDER_PASSWORD);
                }
            });
            
            Transport transport = session.getTransport("smtp");
            transport.connect();
            transport.close();
            
            System.out.println("Email configuration is valid!");
            return true;
            
        } catch (Exception e) {
            System.err.println("Email configuration test failed: " + e.getMessage());
            return false;
        }
    }
}
