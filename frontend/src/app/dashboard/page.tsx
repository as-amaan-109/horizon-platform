'use client'

import { useSession } from 'next-auth/react'
import { useRouter } from 'next/navigation'
import Link from 'next/link'
import { Button } from '@/components/ui/button'
import { Card, CardContent, CardHeader, CardTitle } from '@/components/ui/card'
import { Badge } from '@/components/ui/badge'
import { Progress } from '@/components/ui/progress'
import { BookOpen, Clock, Trophy, ArrowRight, Plus, Brain, Users } from 'lucide-react'
import { formatRelativeTime } from '@/lib/utils'

const mockEnrollments = [
  {
    id: '1',
    course: {
      id: '1',
      title: 'Full Stack Web Development',
      thumbnailUrl: 'https://images.unsplash.com/photo-1498050108023-c5249f4df085?w=400',
      category: 'Web Development',
      instructor: { name: 'Sarah Chen' },
      estimatedHours: 40,
    },
    progress: 65,
    currentChapter: 'Building REST APIs with Node.js',
    lastAccessed: new Date(Date.now() - 2 * 60 * 60 * 1000).toISOString(),
  },
  {
    id: '2',
    course: {
      id: '2',
      title: 'Machine Learning Fundamentals',
      thumbnailUrl: 'https://images.unsplash.com/photo-1555949963-aa79dcee981c?w=400',
      category: 'Data Science',
      instructor: { name: 'Dr. Alex Kumar' },
      estimatedHours: 30,
    },
    progress: 100,
    currentChapter: 'Completed',
    lastAccessed: new Date(Date.now() - 24 * 60 * 60 * 1000).toISOString(),
  },
  {
    id: '3',
    course: {
      id: '3',
      title: 'React Native Mobile Development',
      thumbnailUrl: 'https://images.unsplash.com/photo-1512941937669-90a1b58e7e9c?w=400',
      category: 'Mobile Development',
      instructor: { name: 'Maria Rodriguez' },
      estimatedHours: 25,
    },
    progress: 12,
    currentChapter: 'Setting up Development Environment',
    lastAccessed: new Date(Date.now() - 7 * 24 * 60 * 60 * 1000).toISOString(),
  },
]

export default function DashboardPage() {
  const { data: session, status } = useSession()
  const router = useRouter()

  if (status === 'loading') {
    return (
      <div className="min-h-screen flex items-center justify-center">
        <div className="animate-spin rounded-full h-12 w-12 border-b-2 border-primary" />
      </div>
    )
  }

  if (status === 'unauthenticated') {
    router.push('/auth/signin?callbackUrl=/dashboard')
    return null
  }

  const completedCourses = mockEnrollments.filter(e => e.progress === 100).length
  const inProgressCourses = mockEnrollments.filter(e => e.progress > 0 && e.progress < 100).length
  const totalHours = mockEnrollments.reduce((sum, e) => sum + e.course.estimatedHours, 0)

  return (
    <div className="min-h-screen bg-background">
      {/* Navigation */}
      <nav className="border-b bg-background/95 backdrop-blur sticky top-0 z-50">
        <div className="container mx-auto flex h-16 items-center justify-between px-4">
          <div className="flex items-center gap-8">
            <Link href="/" className="flex items-center gap-2 font-bold text-xl">
              <Brain className="h-8 w-8 text-primary" />
              <span>Horizon</span>
            </Link>
            <div className="hidden md:flex items-center gap-6">
              <Link href="/courses" className="text-sm font-medium transition-colors hover:text-primary">
                Browse Courses
              </Link>
              <Link href="/career-paths" className="text-sm font-medium transition-colors hover:text-primary">
                Career Paths
              </Link>
              <Link href="/dashboard" className="text-sm font-medium text-primary">
                Dashboard
              </Link>
            </div>
          </div>
          <div className="flex items-center gap-4">
            <Link href="/dashboard/settings">
              <Button variant="ghost" size="sm">
                Settings
              </Button>
            </Link>
            <div className="flex items-center gap-3">
              <div className="w-8 h-8 rounded-full bg-primary/10 flex items-center justify-center text-primary font-medium">
                {session?.user?.name?.charAt(0).toUpperCase()}
              </div>
            </div>
          </div>
        </div>
      </nav>

      <main className="container mx-auto px-4 py-8">
        {/* Welcome Header */}
        <div className="mb-8">
          <h1 className="text-3xl font-bold">Welcome back, {session?.user?.name?.split(' ')[0]}!</h1>
          <p className="text-muted-foreground mt-1">Continue your learning journey</p>
        </div>

        {/* Stats Cards */}
        <div className="grid gap-4 md:grid-cols-3 lg:grid-cols-4 mb-8">
          <Card>
            <CardHeader className="flex flex-row items-center justify-between space-y-0 pb-2">
              <CardTitle className="text-sm font-medium">In Progress</CardTitle>
              <BookOpen className="h-4 w-4 text-muted-foreground" />
            </CardHeader>
            <CardContent>
              <div className="text-2xl font-bold">{inProgressCourses}</div>
              <p className="text-xs text-muted-foreground">courses you're learning</p>
            </CardContent>
          </Card>

          <Card>
            <CardHeader className="flex flex-row items-center justify-between space-y-0 pb-2">
              <CardTitle className="text-sm font-medium">Completed</CardTitle>
              <Trophy className="h-4 w-4 text-muted-foreground" />
            </CardHeader>
            <CardContent>
              <div className="text-2xl font-bold">{completedCourses}</div>
              <p className="text-xs text-muted-foreground">courses finished</p>
            </CardContent>
          </Card>

          <Card>
            <CardHeader className="flex flex-row items-center justify-between space-y-0 pb-2">
              <CardTitle className="text-sm font-medium">Total Hours</CardTitle>
              <Clock className="h-4 w-4 text-muted-foreground" />
            </CardHeader>
            <CardContent>
              <div className="text-2xl font-bold">{totalHours}h</div>
              <p className="text-xs text-muted-foreground">of learning content</p>
            </CardContent>
          </Card>

          <Card>
            <CardHeader className="flex flex-row items-center justify-between space-y-0 pb-2">
              <CardTitle className="text-sm font-medium">Certificates</CardTitle>
              <Trophy className="h-4 w-4 text-muted-foreground" />
            </CardHeader>
            <CardContent>
              <div className="text-2xl font-bold">{completedCourses}</div>
              <p className="text-xs text-muted-foreground">verified certificates</p>
            </CardContent>
          </Card>
        </div>

        {/* Continue Learning */}
        <section className="mb-8">
          <div className="flex items-center justify-between mb-4">
            <h2 className="text-2xl font-bold">Continue Learning</h2>
            <Link href="/courses">
              <Button variant="ghost" size="sm">
                Browse All
                <ArrowRight className="ml-2 h-4 w-4" />
              </Button>
            </Link>
          </div>

          <div className="grid gap-6 md:grid-cols-2 lg:grid-cols-3">
            {mockEnrollments.filter(e => e.progress < 100).map((enrollment) => (
              <Link key={enrollment.id} href={`/courses/${enrollment.course.id}/learn`} className="block">
                <Card className="transition-shadow hover:shadow-lg group">
                  <div className="relative aspect-video overflow-hidden rounded-t-lg">
                    <img
                      src={enrollment.course.thumbnailUrl}
                      alt={enrollment.course.title}
                      className="w-full h-full object-cover group-hover:scale-105 transition-transform duration-300"
                    />
                    <div className="absolute bottom-0 left-0 right-0 p-3 bg-gradient-to-t from-black/80 to-transparent">
                      <div className="flex items-center justify-between">
                        <Badge variant="secondary">{enrollment.course.category}</Badge>
                        <span className="text-xs text-white/80">
                          {formatRelativeTime(enrollment.lastAccessed)}
                        </span>
                      </div>
                    </div>
                  </div>
                  <CardContent className="pt-4">
                    <h3 className="font-semibold line-clamp-1">{enrollment.course.title}</h3>
                    <p className="text-sm text-muted-foreground mb-2">
                      {enrollment.course.instructor.name}
                    </p>
                    <div className="space-y-2">
                      <div className="flex items-center justify-between text-sm">
                        <span className="text-muted-foreground">Progress</span>
                        <span className="font-medium">{enrollment.progress}%</span>
                      </div>
                      <Progress value={enrollment.progress} className="h-2" />
                      <p className="text-xs text-muted-foreground">
                        Current: {enrollment.currentChapter}
                      </p>
                    </div>
                  </CardContent>
                </Card>
              </Link>
            ))}
          </div>
        </section>

        {/* Completed Courses */}
        <section className="mb-8">
          <div className="flex items-center justify-between mb-4">
            <h2 className="text-2xl font-bold">Completed Courses</h2>
            <Link href="/dashboard/certificates">
              <Button variant="ghost" size="sm">
                View Certificates
                <ArrowRight className="ml-2 h-4 w-4" />
              </Button>
            </Link>
          </div>

          <div className="grid gap-6 md:grid-cols-2 lg:grid-cols-3">
            {mockEnrollments.filter(e => e.progress === 100).map((enrollment) => (
              <Link key={enrollment.id} href={`/courses/${enrollment.course.id}/certificate`} className="block">
                <Card className="transition-shadow hover:shadow-lg">
                  <div className="relative aspect-video overflow-hidden rounded-t-lg">
                    <img
                      src={enrollment.course.thumbnailUrl}
                      alt={enrollment.course.title}
                      className="w-full h-full object-cover"
                    />
                    <div className="absolute top-3 right-3">
                      <Badge className="bg-green-500 text-white">Completed</Badge>
                    </div>
                  </div>
                  <CardContent className="pt-4">
                    <h3 className="font-semibold line-clamp-1">{enrollment.course.title}</h3>
                    <p className="text-sm text-muted-foreground mb-2">
                      {enrollment.course.instructor.name}
                    </p>
                    <div className="flex items-center gap-2 text-sm text-muted-foreground">
                      <Trophy className="h-4 w-4 text-yellow-500" />
                      <span>Certificate earned</span>
                    </div>
                  </CardContent>
                </Card>
              </Link>
            ))}
          </div>
        </section>

        {/* Quick Actions */}
        <section>
          <h2 className="text-2xl font-bold mb-4">Quick Actions</h2>
          <div className="grid gap-4 md:grid-cols-3">
            <Link href="/courses?category=web-development">
              <Card className="p-6 text-center transition-colors hover:bg-accent cursor-pointer">
                <Plus className="mx-auto h-10 w-10 text-primary mb-3" />
                <h3 className="font-semibold">Start a New Course</h3>
                <p className="text-sm text-muted-foreground mt-1">Browse the course catalog</p>
              </Card>
            </Link>

            <Link href="/career-paths">
              <Card className="p-6 text-center transition-colors hover:bg-accent cursor-pointer">
                <Brain className="mx-auto h-10 w-10 text-primary mb-3" />
                <h3 className="font-semibold">Explore Career Paths</h3>
                <p className="text-sm text-muted-foreground mt-1">AI-generated roadmaps</p>
              </Card>
            </Link>

            <Link href="/dashboard/create-course">
              <Card className="p-6 text-center transition-colors hover:bg-accent cursor-pointer">
                <Users className="mx-auto h-10 w-10 text-primary mb-3" />
                <h3 className="font-semibold">Create a Course</h3>
                <p className="text-sm text-muted-foreground mt-1">Share your knowledge</p>
              </Card>
            </Link>
          </div>
        </section>
      </main>
    </div>
  )
}