import axios from 'axios';
import { useUserStore } from '@/store/modules/user';

export type HouseBindingStatus = 'PENDING' | 'APPROVED' | 'REJECTED' | 'CANCELLED';
export type HouseholdRole = 'OWNER' | 'FAMILY_MEMBER' | 'TENANT';
export type RepairIssueStatus =
  | 'Pending'
  | 'InProgress'
  | 'WaitingConfirm'
  | 'Resolved'
  | 'Reopened'
  | 'Failed'
  | 'Rejected';
export type MutualAidTaskStatus =
  | 'PUBLISHED'
  | 'ACCEPTED'
  | 'COMPLETED'
  | 'CONFIRMED'
  | 'CANCELLED';
export type PointsLedgerType = 'EARN' | 'SPEND' | 'FREEZE' | 'UNFREEZE' | 'REVERSE';

export interface HouseBindingApplication {
  id: number;
  residentID: number;
  houseID?: number;
  areaID?: number;
  buildingName: string;
  unitName: string;
  roomNumber: string;
  householdRole: HouseholdRole;
  proofUrl?: string;
  status: HouseBindingStatus;
  reviewRemark?: string;
  reviewerID?: number;
  createdAt: string;
  reviewedAt?: string;
}

export interface HouseBindingApplicationRequest {
  residentID: number;
  houseID?: number;
  areaID?: number;
  buildingName: string;
  unitName: string;
  roomNumber: string;
  householdRole: HouseholdRole;
  proofUrl?: string;
}

export interface PropertyHouse {
  id: number;
  areaID?: number;
  buildingName: string;
  unitName: string;
  roomNumber: string;
  houseType?: string;
  enabled: boolean;
  createdAt: string;
  updatedAt?: string;
}

export interface PropertyHouseRequest {
  areaID?: number;
  buildingName: string;
  unitName: string;
  roomNumber: string;
  houseType?: string;
  enabled?: boolean;
}

export interface HouseholdMember {
  id: number;
  householdID: number;
  userID: number;
  householdRole: HouseholdRole;
  relation?: string;
  active: boolean;
  createdAt: string;
  revokedAt?: string;
}

export interface HouseholdMemberRequest {
  operatorID: number;
  userID: number;
  householdRole: HouseholdRole;
  relation?: string;
}

export type FamilyDelegationStatus = 'ACTIVE' | 'REVOKED' | 'EXPIRED';

export interface FamilyDelegation {
  id: number;
  grantorID: number;
  granteeID: number;
  scopes: string;
  status: FamilyDelegationStatus;
  expiresAt?: string;
  createdAt: string;
  revokedAt?: string;
}

export interface FamilyDelegationRequest {
  grantorID: number;
  granteeID: number;
  scopes: string;
  expiresAt?: string;
}

export interface PrivacyConsent {
  id: number;
  userID: number;
  consentType: string;
  version: string;
  granted: boolean;
  grantedAt?: string;
  revokedAt?: string;
  createdAt: string;
}

export interface NotificationMessage {
  id: number;
  receiverID: number;
  messageType: string;
  title: string;
  content: string;
  bizType?: string;
  bizID?: number;
  readFlag: boolean;
  createdAt: string;
  readAt?: string;
}

export interface OperationAuditLog {
  id: number;
  operatorID?: number;
  actionType: string;
  bizType: string;
  bizID?: number;
  beforeState?: string;
  afterState?: string;
  remark?: string;
  createdAt: string;
}

export interface AgentExecutionLog {
  id: number;
  userID: number;
  topicID?: number;
  intent: string;
  tools?: string;
  knowledgeHits: number;
  modelProvider: string;
  fallbackUsed: boolean;
  confirmationRequired: boolean;
  latencyMs: number;
  success: boolean;
  errorSummary?: string;
  createdAt: string;
}

export interface RepairIssue {
  id: number;
  residentID: number;
  repairIssueDetails: string;
  repairIssueStatus: RepairIssueStatus | string;
  repairIssueStart: string;
  repairAddress: string;
  repairIssueTitle: string;
  repairIssueCategory: string;
  videoUrl?: string;
  imageUrl?: string;
}

export interface RepairIssueStatusLog {
  id: number;
  repairIssueID: number;
  fromStatus?: string;
  toStatus: string;
  operatorID?: number;
  remark?: string;
  createdAt: string;
}

export interface MutualAidTask {
  id: number;
  publisherID: number;
  helperID?: number;
  areaID?: number;
  category: string;
  title: string;
  description: string;
  serviceAddress?: string;
  pointsReward: number;
  status: MutualAidTaskStatus;
  proofUrl?: string;
  createdAt: string;
  acceptedAt?: string;
  completedAt?: string;
  confirmedAt?: string;
}

export interface MutualAidTaskRequest {
  publisherID: number;
  areaID?: number;
  category: string;
  title: string;
  description: string;
  serviceAddress?: string;
  pointsReward: number;
}

export interface RewardItem {
  id: number;
  rewardName: string;
  description?: string;
  pointsPrice: number;
  stock: number;
  enabled: boolean;
  createdAt: string;
}

export interface RewardRedemption {
  id: number;
  userID: number;
  rewardID: number;
  pointsSpent: number;
  status: string;
  verificationCode: string;
  createdAt: string;
}

export interface RewardItemRequest {
  rewardName: string;
  description?: string;
  pointsPrice: number;
  stock: number;
  enabled?: boolean;
}

export interface PointsAccount {
  id: number;
  userID: number;
  availablePoints: number;
  createdAt: string;
  updatedAt: string;
  version: number;
}

export interface PointsLedger {
  id: number;
  userID: number;
  ledgerType: PointsLedgerType;
  changeAmount: number;
  balanceAfter: number;
  bizType: string;
  bizID: number;
  remark?: string;
  createdAt: string;
}

const client = axios.create({
  baseURL: import.meta.env.VITE_BASE_API_URL,
  timeout: 10_000,
});

client.interceptors.request.use((config) => {
  const token = useUserStore().token;
  if (token && config.headers) {
    config.headers.satoken = token;
  }
  return config;
});

client.interceptors.response.use(
  (response) => response,
  (error) => {
    const message =
      error?.response?.data?.message ||
      error?.response?.data?.error ||
      error?.message ||
      '请求失败，请稍后再试';
    return Promise.reject(new Error(message));
  },
);

export async function listHouseBindings(params?: {
  residentID?: number;
  status?: HouseBindingStatus;
}) {
  const response = await client.get<HouseBindingApplication[]>('/api/house-bindings', {
    params,
  });
  return response.data;
}

export async function listPropertyHouses(onlyEnabled?: boolean) {
  const response = await client.get<PropertyHouse[]>('/api/property-houses', {
    params: onlyEnabled === undefined ? undefined : { onlyEnabled },
  });
  return response.data;
}

export async function createPropertyHouse(payload: PropertyHouseRequest) {
  const response = await client.post<PropertyHouse>('/api/property-houses', payload);
  return response.data;
}

export async function updatePropertyHouse(id: number, payload: PropertyHouseRequest) {
  const response = await client.put<PropertyHouse>(`/api/property-houses/${id}`, payload);
  return response.data;
}

export async function submitHouseBinding(payload: HouseBindingApplicationRequest) {
  const response = await client.post<HouseBindingApplication>('/api/house-bindings', payload);
  return response.data;
}

export async function reviewHouseBinding(
  id: number,
  status: Extract<HouseBindingStatus, 'APPROVED' | 'REJECTED'>,
  reviewerID: number,
  remark?: string,
) {
  const response = await client.patch<HouseBindingApplication>(`/api/house-bindings/${id}/review`, {
    status,
    reviewerID,
    remark,
  });
  return response.data;
}

export async function listMyHouseholds(userID: number, operatorID?: number) {
  const response = await client.get<HouseholdMember[]>('/api/households/mine', {
    params: operatorID ? { userID, operatorID } : { userID },
  });
  return response.data;
}

export async function listHouseholdMembers(
  householdID: number,
  actingUserID?: number,
  operatorID?: number,
) {
  const response = await client.get<HouseholdMember[]>(`/api/households/${householdID}/members`, {
    params: actingUserID && operatorID ? { actingUserID, operatorID } : undefined,
  });
  return response.data;
}

export async function addHouseholdMember(householdID: number, payload: HouseholdMemberRequest) {
  const response = await client.post<HouseholdMember>(
    `/api/households/${householdID}/members`,
    payload,
  );
  return response.data;
}

export async function revokeHouseholdMember(
  householdID: number,
  memberID: number,
  operatorID: number,
) {
  const response = await client.delete<HouseholdMember>(
    `/api/households/${householdID}/members/${memberID}`,
    { params: { operatorID } },
  );
  return response.data;
}

export async function listFamilyDelegations(userID: number) {
  const response = await client.get<FamilyDelegation[]>('/api/family-delegations', {
    params: { userID },
  });
  return response.data;
}

export async function createFamilyDelegation(payload: FamilyDelegationRequest) {
  const response = await client.post<FamilyDelegation>('/api/family-delegations', payload);
  return response.data;
}

export async function revokeFamilyDelegation(id: number, operatorID: number) {
  const response = await client.delete<FamilyDelegation>(`/api/family-delegations/${id}`, {
    params: { operatorID },
  });
  return response.data;
}

export async function listPrivacyConsents(userID: number) {
  const response = await client.get<PrivacyConsent[]>('/api/privacy-consents', {
    params: { userID },
  });
  return response.data;
}

export async function updatePrivacyConsent(
  type: string,
  payload: { userID: number; version: string; granted: boolean },
) {
  const response = await client.put<PrivacyConsent>(`/api/privacy-consents/${type}`, payload);
  return response.data;
}

export async function listNotifications(receiverID: number, operatorID?: number) {
  const response = await client.get<NotificationMessage[]>('/api/notifications', {
    params: operatorID ? { receiverID, operatorID } : { receiverID },
  });
  return response.data;
}

export async function markNotificationRead(id: number, operatorID: number) {
  const response = await client.patch<NotificationMessage>(`/api/notifications/${id}/read`, null, {
    params: { operatorID },
  });
  return response.data;
}

export async function listAuditLogs(params?: {
  operatorID?: number;
  bizType?: string;
  bizID?: number;
}) {
  const response = await client.get<OperationAuditLog[]>('/api/audit-logs', {
    params,
  });
  return response.data;
}

export async function listAgentExecutions(userID?: number) {
  const response = await client.get<AgentExecutionLog[]>('/api/agent/executions', {
    params: userID ? { userID } : undefined,
  });
  return response.data;
}

export async function listRepairIssues(params?: { residentID?: number; operatorID?: number }) {
  const response = await client.get<RepairIssue[]>('/api/repair-issues', { params });
  return response.data;
}

export async function changeRepairIssueStatus(
  id: number,
  status: RepairIssueStatus,
  operatorID: number,
  remark?: string,
) {
  const response = await client.patch<RepairIssue>(`/api/repair-issues/${id}/status`, {
    status,
    operatorID,
    remark,
  });
  return response.data;
}

export async function listRepairIssueStatusHistory(id: number) {
  const response = await client.get<RepairIssueStatusLog[]>(
    `/api/repair-issues/${id}/status-history`,
  );
  return response.data;
}

export async function listMutualAidTasks(params?: {
  status?: MutualAidTaskStatus;
  publisherID?: number;
}) {
  const response = await client.get<MutualAidTask[]>('/api/mutual-aid/tasks', {
    params,
  });
  return response.data;
}

export async function publishMutualAidTask(payload: MutualAidTaskRequest) {
  const response = await client.post<MutualAidTask>('/api/mutual-aid/tasks', payload);
  return response.data;
}

export async function acceptMutualAidTask(id: number, helperID: number, remark?: string) {
  const response = await client.patch<MutualAidTask>(`/api/mutual-aid/tasks/${id}/accept`, {
    helperID,
    remark,
  });
  return response.data;
}

export async function completeMutualAidTask(
  id: number,
  operatorID: number,
  proofUrl?: string,
  remark?: string,
) {
  const response = await client.patch<MutualAidTask>(`/api/mutual-aid/tasks/${id}/complete`, {
    operatorID,
    proofUrl,
    remark,
  });
  return response.data;
}

export async function confirmMutualAidTask(id: number, operatorID: number, remark?: string) {
  const response = await client.patch<MutualAidTask>(`/api/mutual-aid/tasks/${id}/confirm`, {
    operatorID,
    remark,
  });
  return response.data;
}

export async function cancelMutualAidTask(id: number, operatorID: number, remark?: string) {
  const response = await client.patch<MutualAidTask>(`/api/mutual-aid/tasks/${id}/cancel`, {
    operatorID,
    remark,
  });
  return response.data;
}

export async function getPointsAccount(userID: number, operatorID?: number) {
  const response = await client.get<PointsAccount>(`/api/points/accounts/${userID}`, {
    params: operatorID ? { operatorID } : undefined,
  });
  return response.data;
}

export async function listPointsLedger(userID: number, operatorID?: number) {
  const response = await client.get<PointsLedger[]>(`/api/points/ledger/${userID}`, {
    params: operatorID ? { operatorID } : undefined,
  });
  return response.data;
}

export async function listRewards(onlyEnabled?: boolean) {
  const response = await client.get<RewardItem[]>('/api/rewards', {
    params: onlyEnabled === undefined ? undefined : { onlyEnabled },
  });
  return response.data;
}

export async function createReward(payload: RewardItemRequest) {
  const response = await client.post<RewardItem>('/api/rewards', payload);
  return response.data;
}

export async function redeemReward(id: number, userID: number, requestID: string) {
  const response = await client.post<RewardRedemption>(`/api/rewards/${id}/redemptions`, {
    userID,
    requestID,
  });
  return response.data;
}

export async function listRewardRedemptions(userID?: number, operatorID?: number) {
  const response = await client.get<RewardRedemption[]>('/api/rewards/redemptions', {
    params: userID ? (operatorID ? { userID, operatorID } : { userID }) : undefined,
  });
  return response.data;
}

export async function submitRepairIssue(payload: {
  residentID: number;
  repairIssueDetails: string;
  repairAddress: string;
  repairIssueTitle: string;
  repairIssueCategory: string;
  operatorID?: number;
  image?: File;
}) {
  const formData = new FormData();
  formData.append('residentID', String(payload.residentID));
  formData.append('repairIssueDetails', payload.repairIssueDetails);
  formData.append('repairAddress', payload.repairAddress);
  formData.append('repairIssueTitle', payload.repairIssueTitle);
  formData.append('repairIssueCategory', payload.repairIssueCategory);
  formData.append('repairIssueStatus', 'Pending');
  if (payload.operatorID) {
    formData.append('operatorID', String(payload.operatorID));
  }
  if (payload.image) {
    formData.append('image', payload.image);
  }
  const response = await client.post<{ code: number; data: RepairIssue; message?: string }>(
    '/api/repair-issues/uploadRepairIssue',
    formData,
  );
  return response.data.data;
}
