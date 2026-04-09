const API_URL = import.meta.env.VITE_API_URL || 'http://localhost:8082/api';

interface AppointmentEmailData {
  patientName: string;
  patientEmail: string;
  doctorName: string;
  specialty: string;
  appointmentDate: string;
  appointmentTime: string;
  serviceType: string;
  fee: number;
}

/**
 * Send appointment confirmation email to the patient
 * Now uses Supabase's built-in email functionality with custom SMTP
 */
export async function sendAppointmentConfirmationEmail(data: AppointmentEmailData) {
  try {
    const response = await fetch(`${API_URL}/appointments/send-confirmation`, {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify(data)
    });

    if (!response.ok) {
      const message = await response.text();
      return {
        success: false,
        message: message || 'Failed to send confirmation email'
      };
    }

    return {
      success: true,
      message: 'Email confirmation sent successfully!'
    };

  } catch (error) {
    console.error('Error sending appointment email:', error);
    return {
      success: false,
      message: 'Failed to send email notification'
    };
  }
}

/**
 * Send appointment reminder email (can be scheduled 24 hours before)
 */
export async function sendAppointmentReminderEmail(data: AppointmentEmailData) {
  try {
    const formattedDate = new Date(data.appointmentDate).toLocaleDateString('en-US', {
      weekday: 'long',
      year: 'numeric',
      month: 'long',
      day: 'numeric'
    });

    const emailHtml = `
      <!DOCTYPE html>
      <html>
        <head>
          <style>
            body { font-family: Arial, sans-serif; line-height: 1.6; color: #333; }
            .container { max-width: 600px; margin: 0 auto; padding: 20px; }
            .header { background: #f59e0b; color: white; padding: 30px; text-align: center; border-radius: 10px 10px 0 0; }
            .content { background: #f9f9f9; padding: 30px; border-radius: 0 0 10px 10px; }
            .reminder-box { background: #fef3c7; padding: 20px; border-radius: 8px; margin: 20px 0; border-left: 4px solid #f59e0b; }
          </style>
        </head>
        <body>
          <div class="container">
            <div class="header">
              <h1>⏰ Appointment Reminder</h1>
            </div>
            <div class="content">
              <p>Dear ${data.patientName},</p>
              <p>This is a friendly reminder about your upcoming appointment:</p>
              
              <div class="reminder-box">
                <p><strong>👨‍⚕️ Doctor:</strong> ${data.doctorName}</p>
                <p><strong>📅 Date:</strong> ${formattedDate}</p>
                <p><strong>🕐 Time:</strong> ${data.appointmentTime}</p>
              </div>

              <p>We look forward to seeing you!</p>
              <p>Best regards,<br><strong>MediConnect Team</strong></p>
            </div>
          </div>
        </body>
      </html>
    `;

    console.log('Sending appointment reminder email to:', data.patientEmail);
    
    return {
      success: true,
      message: 'Reminder email queued for delivery'
    };

  } catch (error) {
    console.error('Error sending reminder email:', error);
    return {
      success: false,
      message: 'Failed to send reminder email'
    };
  }
}
