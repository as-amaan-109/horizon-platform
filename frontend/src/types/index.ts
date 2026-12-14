export interface User {
  id: string
  email: string
  name: string
  avatar?: string
  role: UserRole
  provider?: AuthProvider
  emailVerified: boolean
  createdAt: string
  updatedAt: string
}

export type UserRole = 'STUDENT' | 'INSTRUCTOR' | 'ADMIN'

export type AuthProvider = 'LOCAL' | 'GOOGLE' | 'GITHUB'

export interface AuthTokens {
  accessToken: string
  refreshToken: string
  expiresIn: number
}

export interface Course {
  id: string
  title: string
  description: string
  thumbnail?: string
  category: string
  level: CourseLevel
  status: CourseStatus
  price: number
  currency: string
  instructorId: string
  instructor?: User
  chapters: Chapter[]
  tags: string[]
  enrollmentCount: number
  rating: number
  reviewCount: number
  estimatedHours: number
  language: string
  requirements: string[]
  learningOutcomes: string[]
  createdAt: string
  updatedAt: string
  publishedAt?: string
}

export type CourseLevel = 'BEGINNER' | 'INTERMEDIATE' | 'ADVANCED'

export type CourseStatus = 'DRAFT' | 'PUBLISHED' | 'ARCHIVED' | 'PENDING_REVIEW'

export interface Chapter {
  id: string
  courseId: string
  title: string
  description: string
  order: number
  duration: number
  contents: ChapterContent[]
  isFree: boolean
  createdAt: string
  updatedAt: string
}

export interface ChapterContent {
  id: string
  chapterId: string
  type: ContentType
  title: string
  content: string
  order: number
  duration: number
  metadata?: Record<string, any>
  createdAt: string
  updatedAt: string
}

export type ContentType = 'VIDEO' | 'TEXT' | 'QUIZ' | 'ASSIGNMENT' | 'CODE' | 'PDF' | 'EMBED'

export interface Fork {
  id: string
  originalCourseId: string
  forkedCourseId: string
  userId: string
  user?: User
  title: string
  description: string
  status: ForkStatus
  changesSummary: string
  createdAt: string
  updatedAt: string
}

export type ForkStatus = 'ACTIVE' | 'MERGED' | 'ABANDONED'

export interface MergeRequest {
  id: string
  forkId: string
  fork?: Fork
  title: string
  description: string
  status: MergeRequestStatus
  reviewerId?: string
  reviewer?: User
  reviewedAt?: string
  reviewNotes?: string
  createdAt: string
  updatedAt: string
}

export type MergeRequestStatus = 'PENDING' | 'APPROVED' | 'REJECTED' | 'MERGED'

export interface Enrollment {
  id: string
  userId: string
  user?: User
  courseId: string
  course?: Course
  progress: number
  completedChapters: string[]
  currentChapterId?: string
  certificateId?: string
  enrolledAt: string
  completedAt?: string
  lastAccessedAt: string
}

export interface Assessment {
  id: string
  courseId: string
  chapterId?: string
  title: string
  description: string
  type: AssessmentType
  questions: Question[]
  passingScore: number
  timeLimit?: number
  maxAttempts: number
  createdAt: string
  updatedAt: string
}

export type AssessmentType = 'QUIZ' | 'EXAM' | 'ASSIGNMENT' | 'PROJECT'

export interface Question {
  id: string
  assessmentId: string
  type: QuestionType
  text: string
  options?: QuestionOption[]
  correctAnswer?: string | string[]
  explanation?: string
  points: number
  order: number
}

export type QuestionType = 'SINGLE_CHOICE' | 'MULTIPLE_CHOICE' | 'TRUE_FALSE' | 'SHORT_ANSWER' | 'CODE'

export interface QuestionOption {
  id: string
  text: string
  isCorrect: boolean
}

export interface Attempt {
  id: string
  assessmentId: string
  userId: string
  answers: Record<string, string | string[]>
  score: number
  passed: boolean
  startedAt: string
  submittedAt?: string
  timeSpent: number
}

export interface AIRequest {
  prompt: string
  context?: Record<string, any>
  model?: string
  temperature?: number
  maxTokens?: number
}

export interface AIResponse {
  content: string
  usage: {
    promptTokens: number
    completionTokens: number
    totalTokens: number
  }
  model: string
}

export interface CareerPath {
  id: string
  title: string
  description: string
  skills: string[]
  courses: string[]
  estimatedMonths: number
  salaryRange?: {
    min: number
    max: number
    currency: string
  }
  demandLevel: 'HIGH' | 'MEDIUM' | 'LOW'
  createdAt: string
}

export interface Certificate {
  id: string
  userId: string
  courseId: string
  enrollmentId: string
  certificateNumber: string
  issuedAt: string
  verifiedAt?: string
  pdfUrl?: string
}

export interface Review {
  id: string
  courseId: string
  userId: string
  user?: User
  rating: number
  comment: string
  createdAt: string
  updatedAt: string
}

export interface Notification {
  id: string
  userId: string
  type: NotificationType
  title: string
  message: string
  data?: Record<string, any>
  read: boolean
  createdAt: string
}

export type NotificationType =
  | 'ENROLLMENT'
  | 'COMPLETION'
  | 'CERTIFICATE'
  | 'MERGE_REQUEST'
  | 'REVIEW'
  | 'ANNOUNCEMENT'
  | 'SYSTEM'

export interface PaginationParams {
  page?: number
  size?: number
  sortBy?: string
  sortDir?: 'asc' | 'desc'
}

export interface SearchParams extends PaginationParams {
  query?: string
  category?: string
  level?: CourseLevel
  status?: CourseStatus
  instructorId?: string
  minPrice?: number
  maxPrice?: number
  tags?: string[]
}