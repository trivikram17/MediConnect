import { Doctor, doctors as localDoctors } from "@/data/doctors";

const API_URL = import.meta.env.VITE_API_URL || 'http://localhost:8081/api'

export interface DoctorProfile {
  id: number;
  userId: number;
  fullName: string;
  email: string;
  phone: string | null;
  specialty: string;
  qualifications: string | null;
  experienceYears: number | null;
  consultationFee: number | null;
  rating: number;
  totalReviews: number;
  bio: string | null;
  licenseNumber: string | null;
  isAvailable: boolean;
}

export class DoctorService {
  /**
   * Fetch all doctors from Java backend
   */
  static async getAllDoctors(): Promise<Doctor[]> {
    try {
      const response = await fetch(`${API_URL}/doctors`);

      if (!response.ok) {
        console.error('Error fetching doctors:', response.statusText);
        return localDoctors;
      }

      const data = await response.json();

      if (!data || data.length === 0) {
        console.log('No doctors in database, using local data');
        return localDoctors;
      }

      return this.transformToDoctors(data as DoctorProfile[]);
    } catch (error) {
      console.error('Failed to fetch doctors:', error);
      return localDoctors;
    }
  }

  /**
   * Fetch a single doctor by ID
   */
  static async getDoctorById(id: string | number): Promise<Doctor | null> {
    try {
      const response = await fetch(`${API_URL}/doctors/${id}`);

      if (!response.ok) {
        console.error('Error fetching doctor:', response.statusText);
        return null;
      }

      const data = await response.json();
      const doctors = this.transformToDoctors([data as DoctorProfile]);
      return doctors[0] || null;
    } catch (error) {
      console.error('Failed to fetch doctor:', error);
      return null;
    }
  }

  /**
   * Search doctors by specialty or name
   */
  static async searchDoctors(query: string): Promise<Doctor[]> {
    try {
      const response = await fetch(`${API_URL}/doctors/search?query=${encodeURIComponent(query)}`);

      if (!response.ok) {
        console.error('Error searching doctors:', response.statusText);
        return [];
      }

      const data = await response.json();
      return this.transformToDoctors(data as DoctorProfile[]);
    } catch (error) {
      console.error('Failed to search doctors:', error);
      return [];
    }
  }

  /**
   * Get doctors by specialty
   */
  static async getDoctorsBySpecialty(specialty: string): Promise<Doctor[]> {
    try {
      const response = await fetch(`${API_URL}/doctors/specialty/${encodeURIComponent(specialty)}`);

      if (!response.ok) {
        return [];
      }

      const data = await response.json();
      return this.transformToDoctors(data as DoctorProfile[]);
    } catch (error) {
      console.error('Failed to fetch doctors by specialty:', error);
      return [];
    }
  }

  /**
   * Get doctors by minimum rating
   */
  static async getDoctorsByRating(minRating: number): Promise<Doctor[]> {
    try {
      const response = await fetch(`${API_URL}/doctors/rating/${minRating}`);

      if (!response.ok) {
        return [];
      }

      const data = await response.json();
      return this.transformToDoctors(data as DoctorProfile[]);
    } catch (error) {
      console.error('Failed to fetch doctors by rating:', error);
      return [];
    }
  }

  /**
   * Update doctor information
   */
  static async updateDoctor(id: number, updates: Partial<DoctorProfile>) {
    try {
      const token = localStorage.getItem('jwtToken');
      const response = await fetch(`${API_URL}/doctors/${id}`, {
        method: 'PUT',
        headers: {
          'Content-Type': 'application/json',
          ...(token && { 'Authorization': `Bearer ${token}` })
        },
        body: JSON.stringify(updates)
      });

      if (!response.ok) {
        console.error('Error updating doctor:', response.statusText);
        throw new Error('Failed to update doctor');
      }

      const data = await response.json();
      return this.transformToDoctors([data as DoctorProfile])[0];
    } catch (error) {
      console.error('Failed to update doctor:', error);
      throw error;
    }
  }

  /**
   * Transform backend data to match our Doctor interface
   */
  private static transformToDoctors(data: DoctorProfile[]): Doctor[] {
    return data.map(doctor => ({
      id: doctor.id.toString(),
      name: doctor.fullName,
      specialty: doctor.specialty,
      hospital: 'MediConnect Medical Center',
      experience: doctor.experienceYears || 0,
      qualification: doctor.qualifications || doctor.licenseNumber || 'Medical License',
      phone: doctor.phone || 'Not provided',
      email: doctor.email,
      image: '/placeholder.svg',
      about: doctor.bio || 'Professional medical practitioner',
      expertise: [doctor.specialty],
      consultationFee: doctor.consultationFee || 0,
      availability: {
        "Monday": "9:00 AM - 5:00 PM",
        "Tuesday": "9:00 AM - 5:00 PM",
        "Wednesday": "9:00 AM - 5:00 PM",
        "Thursday": "9:00 AM - 5:00 PM",
        "Friday": "9:00 AM - 5:00 PM",
        "Saturday": "9:00 AM - 1:00 PM"
      },
      languages: ["English"]
    }));
  }
}