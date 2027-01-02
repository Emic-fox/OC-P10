export type Role = 'CUSTOMER' | 'ADVISOR';

export interface User {
  id: string;
  firstName: string;
  lastName: string;
  role: Role;
}
