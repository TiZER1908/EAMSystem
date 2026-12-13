export type UserRole = 'ADMIN' | 'MASTER' | 'TECHNICIAN' | 'REQUESTER'

export interface User {
  id: number
  username: string
  password: string
  lastName: string
  firstName: string
  middleName: string | null
  role: UserRole
}

export interface UserFilter {
  search: string
  role: UserRole | 'ALL'
  page: number
  size: number
}

export interface ClusterNode {
  name: string
  role: 'Leader' | 'Replica'
  state: 'running' | 'streaming' | 'stopped'
  lagMb: number
}
export interface MonitoringEvent {
  id: number
  timestamp: string
  type: 'INFO' | 'WARNING' | 'CRITICAL'
  message: string
}
export interface AppMetrics {
  health: 'UP' | 'DOWN'
  uptimeSeconds: number
  version: string
  httpRequestsPerSecond: number
  httpAvgResponseTimeMs: number
  errorRatePercentage: number
}
export interface ResourceMetrics {
  jvmHeapUsedMb: number
  jvmHeapMaxMb: number
  cpuUsagePercentage: number
  hikariActiveConnections: number
  hikariMaxConnections: number
  hikariPendingConnections: number
}
export interface MonitoringData {
  cluster: {
    leader: string
    replicasCount: number
    maxReplicationLagMb: number
    haproxyStatus: 'UP' | 'DOWN'
    nodes: ClusterNode[]
    isPaused: boolean
  }
  app: AppMetrics
  resources: ResourceMetrics
}

export interface EventFilter {
  search: string
  type: string
  page: number
  size: number
}
