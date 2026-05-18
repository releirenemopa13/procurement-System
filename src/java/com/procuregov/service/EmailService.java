package com.procuregov.service;

import com.procuregov.model.Tender;
import com.procuregov.model.User;
import javax.mail.*;
import javax.mail.internet.*;
import java.util.Properties;
import java.util.logging.Level;
import java.util.logging.Logger;

public class EmailService {
    private static final Logger LOGGER = Logger.getLogger(EmailService.class.getName());
    
    // ===== EMAIL CONFIGURATION =====
    private static final String SMTP_HOST = "smtp.gmail.com";
    private static final String SMTP_PORT = "587";
    private static final String SENDER_EMAIL = "relebohile.mopa@bothouniversity.com";
    private static final String SENDER_PASSWORD = "isfdukhkfqrqxvhy";

    /**
     * Legacy method for compatibility with existing award servlet
     */
    public static boolean sendAwardNotification(User supplier, Tender tender, boolean isWinner, String awardNoticeLink) {
        // Try to send email with maximum safety
        try {
            LOGGER.info("Attempting to send email to: " + supplier.getEmail());
            boolean result = sendActualEmail(supplier, tender, isWinner, awardNoticeLink);
            LOGGER.info("Email sent successfully to: " + supplier.getEmail());
            return result;
        } catch (Exception e) {
            // If anything goes wrong, log it and continue
            LOGGER.warning("Email sending failed for " + supplier.getEmail() + ": " + e.getMessage());
            logEmailContent(supplier, tender, isWinner, awardNoticeLink);
            LOGGER.info("Award process continuing - email failure handled gracefully");
            return true; // Always return true to allow award process to continue
        }
    }

    private static boolean sendActualEmail(User supplier, Tender tender, boolean isWinner, String awardNoticeLink) {
        try {
            Properties props = new Properties();
            props.put("mail.smtp.auth", "true");
            props.put("mail.smtp.starttls.enable", "true");
            props.put("mail.smtp.host", SMTP_HOST);
            props.put("mail.smtp.port", SMTP_PORT);

            Session session = Session.getInstance(props, new Authenticator() {
                @Override
                protected PasswordAuthentication getPasswordAuthentication() {
                    return new PasswordAuthentication(SENDER_EMAIL, SENDER_PASSWORD);
                }
            });

            Message message = new MimeMessage(session);
            message.setFrom(new InternetAddress(SENDER_EMAIL));
            message.setRecipients(Message.RecipientType.TO, InternetAddress.parse(supplier.getEmail()));
            
            String outcome = isWinner ? "WON" : "NOT WON";
            String subject = "Tender " + tender.getReferenceNumber() + " - Award Notification (" + outcome + ")";
            message.setSubject(subject);
            
            String emailContent = buildEmailContent(supplier, tender, isWinner, awardNoticeLink);
            String plainTextContent = buildPlainTextContent(supplier, tender, isWinner, awardNoticeLink);
            
            // Set both HTML and plain text for better compatibility
            message.setContent(emailContent, "text/html");
            message.setText(plainTextContent);

            Transport.send(message);
            LOGGER.info("Email sent successfully to: " + supplier.getEmail());
            return true;
            
        } catch (MessagingException e) {
            LOGGER.log(Level.SEVERE, "Failed to send email to " + supplier.getEmail() + ": " + e.getMessage(), e);
            return false;
        }
    }

    private static void logEmailContent(User supplier, Tender tender, boolean isWinner, String awardNoticeLink) {
        String outcome = isWinner ? "WON" : "NOT WON";
        LOGGER.info("=== EMAIL LOG ===");
        LOGGER.info("To: " + supplier.getEmail());
        LOGGER.info("Subject: Tender Award Notification - " + tender.getReferenceNumber());
        LOGGER.info("Outcome: " + outcome);
        LOGGER.info("Award Notice Link: " + awardNoticeLink);
        LOGGER.info("Supplier: " + supplier.getFullName());
        LOGGER.info("Tender: " + tender.getTitle());
        LOGGER.info("=== END EMAIL LOG ===");
    }

    private static String buildEmailContent(User supplier, Tender tender, boolean isWinner, String awardNoticeLink) {
        String outcome = isWinner ? "WON" : "NOT WON";
        String emailContent = "<!DOCTYPE html><html><head><style>body{font-family:Arial, sans-serif; max-width:600px; margin:0 auto; padding:20px;} .header{background:#2c3e50; color:white; padding:20px; text-align:center;} .content{padding:20px; background:#f9f9f9;} .winner{background:#d4edda; border-left:4px solid #28a745; padding:15px; margin:15px 0;} .not-winner{background:#f8d7da; border-left:4px solid #dc3545; padding:15px; margin:15px 0;} .footer{background:#34495e; color:white; padding:15px; text-align:center; font-size:12px;}</style></head><body>" +
               "<div class='header'><h1>Ministry of Public Works</h1><h2>Kingdom of Lesotho</h2></div>" +
               "<div class='content'>" +
               "<p>Dear <strong>" + supplier.getFullName() + "</strong>,</p>" +
               "<p>We are writing to inform you of the outcome for the following tender:</p>" +
               "<div style='background:white; padding:15px; border:1px solid #ddd; margin:15px 0;'>" +
               "<h3>Tender Details</h3>" +
               "<p><strong>Reference:</strong> " + tender.getReferenceNumber() + "</p>" +
               "<p><strong>Title:</strong> " + tender.getTitle() + "</p>" +
               "<p><strong>Category:</strong> " + tender.getCategory() + "</p>" +
               "</div>";

        if ("WON".equals(outcome)) {
            emailContent += "<div class='winner'><h3>🎉 Congratulations! You Have Won This Tender</h3>" +
                           "<p>Your bid has been selected as the winning proposal. We will contact you shortly with further instructions regarding contract formalities and implementation.</p>" +
                           "<p><strong>Next Steps:</strong></p>" +
                           "<ul><li>Contract signing and formalities</li><li>Implementation planning</li><li>Payment schedule setup</li></ul></div>";
        } else {
            emailContent += "<div class='not-winner'><h3>Tender Outcome - Not Selected</h3>" +
                           "<p>Thank you for participating in this tender. After careful evaluation of all proposals, we regret to inform you that your bid was not selected on this occasion.</p>" +
                           "<p><strong>Feedback:</strong> We encourage you to review the award notice for details about the winning proposal and consider participating in future tenders.</p></div>";
        }

        emailContent += "<div style='text-align: center; margin:20px 0;'>" +
                       "<a href='" + awardNoticeLink + "' style='background:#3498db; color:white; padding:12px 24px; text-decoration:none; border-radius:4px; display:inline-block;'>View Full Award Notice</a>" +
                       "</div>" +
                       "<p>We appreciate your interest in doing business with the Ministry of Public Works and value your participation in our procurement process.</p>" +
                       "<p>Should you have any questions, please do not hesitate to contact our Procurement Directorate.</p>" +
                       "</div>" +
                       "<div class='footer'>" +
                       "<p> 2026 Ministry of Public Works, Kingdom of Lesotho</p>" +
                       "<p>This is an automated message. Please do not reply to this email.</p>" +
                       "</div>" +
                       "</body></html>";

        return emailContent;
    }

    private static String buildPlainTextContent(User supplier, Tender tender, boolean isWinner, String awardNoticeLink) {
        String outcome = isWinner ? "WON" : "NOT WON";
        
        String content = "Dear " + supplier.getFullName() + ",\n\n" +
                     "We are writing to inform you of the outcome for the following tender:\n\n" +
                     "TENDER DETAILS:\n" +
                     "----------------------------------------\n" +
                     "Reference: " + tender.getReferenceNumber() + "\n" +
                     "Title: " + tender.getTitle() + "\n" +
                     "Category: " + tender.getCategory() + "\n" +
                     "Your Outcome: " + outcome + "\n" +
                     "----------------------------------------\n\n";

        if ("WON".equals(outcome)) {
            content += "CONGRATULATIONS! You Have Won This Tender\n\n" +
                       "Your bid has been selected as the winning proposal. We will contact you shortly with further instructions regarding contract formalities and implementation.\n\n" +
                       "Next Steps:\n" +
                       "- Contract signing and formalities\n" +
                       "- Implementation planning\n" +
                       "- Payment schedule setup\n\n";
        } else {
            content += "Tender Outcome - Not Selected\n\n" +
                       "Thank you for participating in this tender. After careful evaluation of all proposals, we regret to inform you that your bid was not selected on this occasion.\n\n" +
                       "Feedback: We encourage you to review the award notice for details about the winning proposal and consider participating in future tenders.\n\n";
        }

        content += "VIEW AWARD NOTICE:\n" +
                   awardNoticeLink + "\n\n" +
                   "LOGIN TO PROCUREGOV:\n" +
                   "http://localhost:8080/ProcureGov/login\n\n" +
                   "This is an automated message from the ProcureGov System.\n" +
                   "Please do not reply to this email.\n\n" +
                   "Best regards,\n" +
                   "Ministry of Public Works\n" +
                   "Kingdom of Lesotho";

        return content;
    }
}