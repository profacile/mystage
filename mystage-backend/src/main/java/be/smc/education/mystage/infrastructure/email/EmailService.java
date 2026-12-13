package be.smc.education.mystage.infrastructure.email;

import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.scheduling.annotation.Async;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j
public class EmailService {

    private final JavaMailSender mailSender;

    @Value("${app.frontend-base-url}")
    private String frontendBaseUrl;

    @Value("${app.mail.from}")
    private String fromAddress;

    @Async
    public void sendApplicationAccepted(
            String studentEmail, String studentName,
            String companyName, String internshipTitle) {
        sendEmail(
                studentEmail,
                "🎉 Votre candidature a été acceptée — " + internshipTitle,
                buildAcceptedTemplate(studentName, companyName, internshipTitle)
        );
    }

    @Async
    public void sendApplicationRejected(
            String studentEmail, String studentName,
            String companyName, String internshipTitle) {
        sendEmail(
                studentEmail,
                "Résultat de votre candidature — " + internshipTitle,
                buildRejectedTemplate(studentName, companyName, internshipTitle)
        );
    }

    @Async
    public void sendNewApplicationToCompany(
            String companyEmail, String companyName,
            String studentName, String internshipTitle) {
        sendEmail(
                companyEmail,
                "📬 Nouvelle candidature reçue — " + internshipTitle,
                buildNewApplicationTemplate(companyName, studentName, internshipTitle)
        );
    }

    @Async
    public void sendApplicationConfirmedToCompany(
            String companyEmail, String companyName,
            String studentName, String internshipTitle) {
        sendEmail(
                companyEmail,
                "Match confirme - " + internshipTitle,
                buildStudentConfirmedTemplate(companyName, studentName, internshipTitle)
        );
    }

    @Async
    public void sendApplicationDeclinedToCompany(
            String companyEmail, String companyName,
            String studentName, String internshipTitle) {
        sendEmail(
                companyEmail,
                "Candidature declinee par l'etudiant - " + internshipTitle,
                buildStudentDeclinedTemplate(companyName, studentName, internshipTitle)
        );
    }

    @Async
    public void sendMatchConfirmedToAdmin(
            String adminEmail,
            String studentName,
            String companyName,
            String internshipTitle,
            Long applicationId) {
        sendEmail(
                adminEmail,
                "Nouveau match confirme - " + internshipTitle,
                buildAdminMatchConfirmedTemplate(studentName, companyName, internshipTitle, applicationId)
        );
    }

    // ── Envoi ──────────────────────────────────

    private void sendEmail(String to, String subject, String htmlBody) {
        try {
            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");
            helper.setFrom(fromAddress);
            helper.setTo(to);
            helper.setSubject(subject);
            helper.setText(htmlBody, true);
            mailSender.send(message);
            log.info("Email envoyé à {} : {}", to, subject);
        } catch (MessagingException e) {
            log.error("Erreur envoi email à {} : {}", to, e.getMessage());
        }
    }

    // ── Templates HTML ─────────────────────────

    private String buildAcceptedTemplate(String studentName, String companyName, String internshipTitle) {
        return """
                <div style="font-family:Arial,sans-serif;max-width:600px;margin:auto;padding:32px;background:#f9fafb;border-radius:12px">
                  <div style="background:#1a56db;padding:24px;border-radius:8px;text-align:center;margin-bottom:24px">
                    <h1 style="color:white;margin:0;font-size:24px">StageFacile</h1>
                  </div>
                  <h2 style="color:#111827">Felicitations, %s !</h2>
                  <p style="color:#374151;line-height:1.6">
                    Votre candidature pour le stage <strong>%s</strong> chez <strong>%s</strong>
                    a ete <span style="color:#065f46;font-weight:bold">acceptee par l'entreprise</span>.
                  </p>
                  <p style="color:#374151;line-height:1.6">
                    Connectez-vous a StageFacile pour confirmer votre interet.
                    StageFacile prevenira ensuite l'entreprise et suivra la partie documents et convention de stage.
                  </p>
                  <a href="%s/my-applications"
                    style="display:inline-block;background:#1a56db;color:white;padding:12px 24px;border-radius:8px;text-decoration:none;margin-top:16px;font-weight:bold">
                    Voir mes candidatures
                  </a>
                  <p style="color:#9ca3af;font-size:12px;margin-top:32px">StageFacile — La plateforme de stages belge</p>
                </div>
                """.formatted(studentName, internshipTitle, companyName, frontendBaseUrl);
    }

    private String buildRejectedTemplate(String studentName, String companyName, String internshipTitle) {
        return """
                <div style="font-family:Arial,sans-serif;max-width:600px;margin:auto;padding:32px;background:#f9fafb;border-radius:12px">
                  <div style="background:#1a56db;padding:24px;border-radius:8px;text-align:center;margin-bottom:24px">
                    <h1 style="color:white;margin:0;font-size:24px">StageFacile</h1>
                  </div>
                  <h2 style="color:#111827">Bonjour %s,</h2>
                  <p style="color:#374151;line-height:1.6">
                    Nous vous informons que votre candidature pour le stage <strong>%s</strong>
                    chez <strong>%s</strong> n'a pas été retenue.
                  </p>
                  <p style="color:#374151;line-height:1.6">
                    Ne vous découragez pas — de nombreuses autres opportunités vous attendent sur StageFacile !
                  </p>
                  <a href="https://mystage.be/internships"
                    style="display:inline-block;background:#1a56db;color:white;padding:12px 24px;border-radius:8px;text-decoration:none;margin-top:16px;font-weight:bold">
                    Voir les offres disponibles
                  </a>
                  <p style="color:#9ca3af;font-size:12px;margin-top:32px">StageFacile — La plateforme de stages belge</p>
                </div>
                """.formatted(studentName, internshipTitle, companyName);
    }

    private String buildNewApplicationTemplate(String companyName, String studentName, String internshipTitle) {
        return """
                <div style="font-family:Arial,sans-serif;max-width:600px;margin:auto;padding:32px;background:#f9fafb;border-radius:12px">
                  <div style="background:#1a56db;padding:24px;border-radius:8px;text-align:center;margin-bottom:24px">
                    <h1 style="color:white;margin:0;font-size:24px">StageFacile</h1>
                  </div>
                  <h2 style="color:#111827">📬 Nouvelle candidature reçue</h2>
                  <p style="color:#374151;line-height:1.6">
                    Bonjour <strong>%s</strong>,
                  </p>
                  <p style="color:#374151;line-height:1.6">
                    <strong>%s</strong> vient de postuler à votre offre <strong>%s</strong>.
                  </p>
                  <a href="https://mystage.be/company/internships"
                    style="display:inline-block;background:#1a56db;color:white;padding:12px 24px;border-radius:8px;text-decoration:none;margin-top:16px;font-weight:bold">
                    Voir la candidature
                  </a>
                  <p style="color:#9ca3af;font-size:12px;margin-top:32px">StageFacile — La plateforme de stages belge</p>
                </div>
                """.formatted(companyName, studentName, internshipTitle);
    }

    private String buildStudentConfirmedTemplate(String companyName, String studentName, String internshipTitle) {
        return """
                <div style="font-family:Arial,sans-serif;max-width:600px;margin:auto;padding:32px;background:#f9fafb;border-radius:12px">
                  <div style="background:#1a56db;padding:24px;border-radius:8px;text-align:center;margin-bottom:24px">
                    <h1 style="color:white;margin:0;font-size:24px">StageFacile</h1>
                  </div>
                  <h2 style="color:#111827">Match confirme</h2>
                  <p style="color:#374151;line-height:1.6">Bonjour <strong>%s</strong>,</p>
                  <p style="color:#374151;line-height:1.6">
                    <strong>%s</strong> a confirme son interet pour votre offre <strong>%s</strong>.
                  </p>
                  <p style="color:#374151;line-height:1.6">
                    L'equipe StageFacile va maintenant prendre le relais: contact des deux parties, verification des documents,
                    convention de stage et dates de demarrage.
                  </p>
                  <a href="%s/company/internships"
                    style="display:inline-block;background:#1a56db;color:white;padding:12px 24px;border-radius:8px;text-decoration:none;margin-top:16px;font-weight:bold">
                    Confirmer mon interet
                  </a>
                  <p style="color:#9ca3af;font-size:12px;margin-top:32px">StageFacile - La plateforme de stages belge</p>
                </div>
                """.formatted(companyName, studentName, internshipTitle, frontendBaseUrl);
    }

    private String buildStudentDeclinedTemplate(String companyName, String studentName, String internshipTitle) {
        return """
                <div style="font-family:Arial,sans-serif;max-width:600px;margin:auto;padding:32px;background:#f9fafb;border-radius:12px">
                  <div style="background:#1a56db;padding:24px;border-radius:8px;text-align:center;margin-bottom:24px">
                    <h1 style="color:white;margin:0;font-size:24px">StageFacile</h1>
                  </div>
                  <h2 style="color:#111827">Candidature declinee</h2>
                  <p style="color:#374151;line-height:1.6">Bonjour <strong>%s</strong>,</p>
                  <p style="color:#374151;line-height:1.6">
                    <strong>%s</strong> a decline votre proposition pour le stage <strong>%s</strong>.
                  </p>
                  <p style="color:#374151;line-height:1.6">
                    Vous pouvez continuer le traitement des autres candidatures depuis votre espace entreprise.
                  </p>
                  <p style="color:#9ca3af;font-size:12px;margin-top:32px">StageFacile - La plateforme de stages belge</p>
                </div>
                """.formatted(companyName, studentName, internshipTitle);
    }

    private String buildAdminMatchConfirmedTemplate(String studentName, String companyName, String internshipTitle, Long applicationId) {
        return """
                <div style="font-family:Arial,sans-serif;max-width:600px;margin:auto;padding:32px;background:#f9fafb;border-radius:12px">
                  <div style="background:#1a56db;padding:24px;border-radius:8px;text-align:center;margin-bottom:24px">
                    <h1 style="color:white;margin:0;font-size:24px">StageFacile</h1>
                  </div>
                  <h2 style="color:#111827">Nouveau match confirme</h2>
                  <p style="color:#374151;line-height:1.6">
                    Les deux parties ont confirme leur interet pour un stage.
                  </p>
                  <ul style="color:#374151;line-height:1.8">
                    <li><strong>Etudiant:</strong> %s</li>
                    <li><strong>Entreprise:</strong> %s</li>
                    <li><strong>Stage:</strong> %s</li>
                    <li><strong>Candidature:</strong> #%d</li>
                  </ul>
                  <p style="color:#374151;line-height:1.6">
                    Action recommandee: contacter l'etudiant et l'entreprise, puis suivre les documents,
                    la convention de stage et la date de demarrage.
                  </p>
                  <a href="%s/admin/matches"
                    style="display:inline-block;background:#1a56db;color:white;padding:12px 24px;border-radius:8px;text-decoration:none;margin-top:16px;font-weight:bold">
                    Ouvrir le suivi admin
                  </a>
                  <p style="color:#9ca3af;font-size:12px;margin-top:32px">StageFacile - La plateforme de stages belge</p>
                </div>
                """.formatted(studentName, companyName, internshipTitle, applicationId, frontendBaseUrl);
    }

    @Async
    public void sendPasswordReset(String email, String token) {
        String resetUrl = frontendBaseUrl + "/reset-password?token=" + token;
        sendEmail(
                email,
                "🔐 Réinitialisation de votre mot de passe — StageFacile",
                buildPasswordResetTemplate(resetUrl)
        );
    }

    private String buildPasswordResetTemplate(String resetUrl) {
        return """
                <div style="font-family:Arial,sans-serif;max-width:600px;margin:auto;padding:32px;background:#f9fafb;border-radius:12px">
                  <div style="background:#1a56db;padding:24px;border-radius:8px;text-align:center;margin-bottom:24px">
                    <h1 style="color:white;margin:0;font-size:24px">StageFacile</h1>
                  </div>
                  <h2 style="color:#111827">🔐 Réinitialisation de mot de passe</h2>
                  <p style="color:#374151;line-height:1.6">
                    Vous avez demandé la réinitialisation de votre mot de passe.
                    Cliquez sur le bouton ci-dessous pour choisir un nouveau mot de passe.
                  </p>
                  <p style="color:#374151;line-height:1.6">
                    Ce lien est valable pendant <strong>1 heure</strong>.
                  </p>
                  <a href="%s"
                    style="display:inline-block;background:#1a56db;color:white;padding:12px 24px;border-radius:8px;text-decoration:none;margin-top:16px;font-weight:bold">
                    Réinitialiser mon mot de passe
                  </a>
                  <p style="color:#9ca3af;font-size:12px;margin-top:32px">
                    Si vous n'avez pas demandé cette réinitialisation, ignorez cet email.
                  </p>
                  <p style="color:#9ca3af;font-size:12px">StageFacile — La plateforme de stages belge</p>
                </div>
                """.formatted(resetUrl);
    }

    // ── Alertes e-mail ─────────────────────────

    /** Une offre résumée pour l'e-mail d'alerte. */
    public record AlertOffer(Long id, String title, String companyName, String location) {
    }

    /**
     * Envoi synchrone : le job d'alertes doit savoir si l'envoi a échoué
     * pour retenter au prochain passage.
     */
    public void sendJobAlert(String to, String firstName, String alertLabel,
                             java.util.List<AlertOffer> offers, long totalCount, String searchQuery) {
        String subject = totalCount == 1
                ? "1 nouvelle offre de stage pour votre alerte"
                : totalCount + " nouvelles offres de stage pour votre alerte";
        sendEmail(to, subject, buildJobAlertTemplate(firstName, alertLabel, offers, totalCount, searchQuery));
    }

    private String buildJobAlertTemplate(String firstName, String alertLabel,
                                         java.util.List<AlertOffer> offers, long totalCount, String searchQuery) {
        StringBuilder items = new StringBuilder();
        for (AlertOffer offer : offers) {
            items.append("""
                    <li style="margin-bottom:14px">
                      <a href="%s/internships/%d" style="color:#1a56db;font-weight:bold;text-decoration:none">%s</a><br/>
                      <span style="color:#6b7280;font-size:13px">%s%s</span>
                    </li>
                    """.formatted(
                    frontendBaseUrl, offer.id(),
                    esc(offer.title()),
                    esc(offer.companyName()),
                    offer.location() == null || offer.location().isBlank() ? "" : " · " + esc(offer.location())));
        }
        String more = totalCount > offers.size()
                ? "<p style=\"color:#374151\">… et %d autre(s).</p>".formatted(totalCount - offers.size())
                : "";
        return """
                <div style="font-family:Arial,sans-serif;max-width:600px;margin:auto;padding:32px;background:#f9fafb;border-radius:12px">
                  <div style="background:#1a56db;padding:24px;border-radius:8px;text-align:center;margin-bottom:24px">
                    <h1 style="color:white;margin:0;font-size:24px">StageFacile</h1>
                  </div>
                  <h2 style="color:#111827">Bonjour %s,</h2>
                  <p style="color:#374151;line-height:1.6">De nouvelles offres correspondent à votre alerte <strong>%s</strong> :</p>
                  <ul style="padding-left:18px">%s</ul>
                  %s
                  <a href="%s/internships%s"
                    style="display:inline-block;background:#1a56db;color:white;padding:12px 24px;border-radius:8px;text-decoration:none;margin-top:8px;font-weight:bold">
                    Voir toutes les offres
                  </a>
                  <p style="color:#9ca3af;font-size:12px;margin-top:32px">
                    Vous recevez cet e-mail car vous avez créé une alerte sur StageFacile.
                    Gérez ou supprimez vos alertes depuis <a href="%s/profile" style="color:#9ca3af">votre profil</a>.
                  </p>
                </div>
                """.formatted(esc(firstName), esc(alertLabel), items, more,
                frontendBaseUrl, searchQuery, frontendBaseUrl);
    }

    private static String esc(String value) {
        return value == null ? "" : org.springframework.web.util.HtmlUtils.htmlEscape(value);
    }
}
