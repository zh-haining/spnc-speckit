export interface ApiResponse<T> {
  requestId: string;
  data: T;
}
export interface Company {
  id: number;
  name?: string;
  code?: string;
  isCompanyAdmin: boolean;
}
export interface LoginResult {
  userId: number;
  username: string;
  platformAdmin: boolean;
  companyAdmin: boolean;
  companyId: number;
  companies: Company[];
  companySelected: boolean;
}
