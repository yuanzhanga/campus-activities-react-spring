export type Role = 'COMMITTEE' | 'ORGANIZER' | 'STUDENT' | 'VENUE' | 'LEADER';

export interface User {
  id: number;
  username: string;
  name: string;
  role: Role;
  year?: string;
  major?: string;
}

export interface Activity {
  id: number;
  clubId: number;
  clubName: string;
  title: string;
  category: string;
  description: string;
  rules: string;
  venueId: number;
  venueName: string;
  venueAddress: string;
  startAt: string;
  endAt: string;
  capacity: number;
  registered: number;
  waitlisted: number;
  checkedIn: number;
  projectStatus: string;
  venueStatus: string;
  status: string;
  myStatus?: string;
  checkinOpen: boolean;
  checkinCode?: string;
  audienceGrade?: string;
  safetyPlan?: string;
  budgetTotal?: number;
}

export interface Club {
  id: number;
  name: string;
  category: string;
  adviser: string;
  ownerName: string;
  status: string;
  grade: string;
  memberCount: number;
}

export interface Venue {
  id: number;
  name: string;
  address: string;
  capacity: number;
  openMinute: number;
  closeMinute: number;
  offCampus: boolean;
}

export interface Notification {
  id: number;
  activityId: number;
  message: string;
  createdAt: string;
  readAt: string | null;
}

export interface Workspace {
  user: User;
  stats: {
    publishedActivities: number;
    openActivities: number;
    pendingActivities: number;
    registeredCount: number;
  };
  activities: Activity[];
  clubs: Club[];
  venues: Venue[];
  recommendations: Activity[];
  notifications: Notification[];
  unreadCount: number;
}
