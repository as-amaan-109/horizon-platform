'use client'

import { useState } from 'react'
import { useSearchParams, useRouter } from 'next/navigation'
import Link from 'next/link'
import { Button } from '@/components/ui/button'
import { Input } from '@/components/ui/input'
import { Label } from '@/components/ui/label'
import { Select, SelectContent, SelectItem, SelectTrigger, SelectValue } from '@/components/ui/select'
import { Card, CardContent, CardFooter, CardHeader, CardTitle } from '@/components/ui/card'
import { Badge } from '@/components/ui/badge'
import { Search, Filter, ChevronLeft, ChevronRight, Brain, BookOpen, Zap, Users } from 'lucide-react'
import { formatDate } from '@/lib/utils'

const categories = ['All', 'Web Development', 'Data Science', 'Mobile Development', 'DevOps', 'AI/ML', 'Cybersecurity', 'Design']
const levels = ['All', 'BEGINNER', 'INTERMEDIATE', 'ADVANCED']
const sortOptions = [
  { value: 'publishedAt_desc', label: 'Newest' },
  { value: 'publishedAt_asc', label: 'Oldest' },
  { value: 'rating_desc', label: 'Highest Rated' },
  { value: 'enrollmentCount_desc', label: 'Most Popular' },
  { value: 'price_asc', label: 'Price: Low to High' },
  { value: 'price_desc', label: 'Price: High to Low' },
]

const mockCourses = [
  {
    id: '1',
    title: 'Full Stack Web Development with React & Node.js',
    description: 'Build complete web applications from frontend to backend. Learn React, Node.js, Express, MongoDB, and deployment.',
    thumbnailUrl: 'https://images.unsplash.com/photo-1498050108023-c5249f4df085?w=400',
    category: 'Web Development',
    level: 'BEGINNER',
    price: 0,
    currency: 'USD',
    instructor: { name: 'Sarah Chen', avatarUrl: null },
    enrollmentCount: 12500,
    rating: 4.8,
    reviewCount: 892,
    estimatedHours: 40,
    tags: ['React', 'Node.js', 'MongoDB', 'TypeScript'],
    publishedAt: new Date('2024-01-15').toISOString(),
  },
  {
    id: '2',
    title: 'Machine Learning Fundamentals with Python',
    description: 'Master the fundamentals of machine learning including supervised, unsupervised learning, and neural networks.',
    thumbnailUrl: 'https://images.unsplash.com/photo-1555949963-aa79dcee981c?w=400',
    category: 'Data Science',
    level: 'INTERMEDIATE',
    price: 79.99,
    currency: 'USD',
    instructor: { name: 'Dr. Alex Kumar', avatarUrl: null },
    enrollmentCount: 8200,
    rating: 4.9,
    reviewCount: 567,
    estimatedHours: 30,
    tags: ['Python', 'scikit-learn', 'TensorFlow', 'Pandas'],
    publishedAt: new Date('2024-02-20').toISOString(),
  },
  {
    id: '3',
    title: 'React Native Mobile Development',
    description: 'Build cross-platform mobile apps with React Native. From setup to app store deployment.',
    thumbnailUrl: 'https://images.unsplash.com/photo-1512941937669-90a1b58e7e9c?w=400',
    category: 'Mobile Development',
    level: 'INTERMEDIATE',
    price: 59.99,
    currency: 'USD',
    instructor: { name: 'Maria Rodriguez', avatarUrl: null },
    enrollmentCount: 5400,
    rating: 4.7,
    reviewCount: 324,
    estimatedHours: 25,
    tags: ['React Native', 'Expo', 'TypeScript', 'iOS', 'Android'],
    publishedAt: new Date('2024-03-10').toISOString(),
  },
  {
    id: '4',
    title: 'DevOps Fundamentals: CI/CD with GitHub Actions',
    description: 'Learn modern DevOps practices including containerization, CI/CD pipelines, and cloud deployment.',
    thumbnailUrl: 'https://images.unsplash.com/photo-1667372393119-3d4c48d07fc9?w=400',
    category: 'DevOps',
    level: 'BEGINNER',
    price: 0,
    currency: 'USD',
    instructor: { name: 'James Wilson', avatarUrl: null },
    enrollmentCount: 15600,
    rating: 4.6,
    reviewCount: 1123,
    estimatedHours: 20,
    tags: ['Docker', 'Kubernetes', 'GitHub Actions', 'AWS'],
    publishedAt: new Date('2024-01-05').toISOString(),
  },
  {
    id: '5',
    title: 'Advanced AI: Building LLM Applications',
    description: 'Build production-ready applications with Large Language Models. RAG, fine-tuning, and deployment.',
    thumbnailUrl: 'https://images.unsplash.com/photo-1677442136019-21780ecad995?w=400',
    category: 'AI/ML',
    level: 'ADVANCED',
    price: 149.99,
    currency: 'USD',
    instructor: { name: 'Dr. Priya Patel', avatarUrl: null },
    enrollmentCount: 3200,
    rating: 4.9,
    reviewCount: 189,
    estimatedHours: 35,
    tags: ['LLM', 'LangChain', 'Vector DBs', 'OpenAI', 'Anthropic'],
    publishedAt: new Date('2024-04-01').toISOString(),
  },
  {
    id: '6',
    title: 'Cybersecurity Fundamentals: Ethical Hacking',
    description: 'Learn ethical hacking techniques, vulnerability assessment, and penetration testing methodologies.',
    thumbnailUrl: 'https://images.unsplash.com/photo-1550751827-4bd374c3f58b?w=400',
    category: 'Cybersecurity',
    level: 'BEGINNER',
    price: 89.99,
    currency: 'USD',
    instructor: { name: 'Michael Torres', avatarUrl: null },
    enrollmentCount: 7800,
    rating: 4.8,
    reviewCount: 445,
    estimatedHours: 28,
    tags: ['Kali Linux', 'Burp Suite', 'Metasploit', 'OWASP'],
    publishedAt: new Date('2024-02-28').toISOString(),
  },
]

export default function CoursesPage() {
  const searchParams = useSearchParams()
  const router = useRouter()

  const [query, setQuery] = useState(searchParams.get('q') || '')
  const [category, setCategory] = useState(searchParams.get('category') || 'All')
  const [level, setLevel] = useState(searchParams.get('level') || 'All')
  const [sort, setSort] = useState(searchParams.get('sort') || 'publishedAt_desc')
  const [page, setPage] = useState(parseInt(searchParams.get('page') || '1'))
  const [showFilters, setShowFilters] = useState(false)

  const filteredCourses = mockCourses.filter(course => {
    const matchesQuery = !query ||
      course.title.toLowerCase().includes(query.toLowerCase()) ||
      course.description.toLowerCase().includes(query.toLowerCase()) ||
      course.tags.some(tag => tag.toLowerCase().includes(query.toLowerCase()))
    const matchesCategory = category === 'All' || course.category === category
    const matchesLevel = level === 'All' || course.level === level
    return matchesQuery && matchesCategory && matchesLevel
  })

  const sortedCourses = [...filteredCourses].sort((a, b) => {
    switch (sort) {
      case 'publishedAt_desc':
        return new Date(b.publishedAt).getTime() - new Date(a.publishedAt).getTime()
      case 'publishedAt_asc':
        return new Date(a.publishedAt).getTime() - new Date(b.publishedAt).getTime()
      case 'rating_desc':
        return b.rating - a.rating
      case 'enrollmentCount_desc':
        return b.enrollmentCount - a.enrollmentCount
      case 'price_asc':
        return a.price - b.price
      case 'price_desc':
        return b.price - a.price
      default:
        return 0
    }
  })

  const updateFilters = () => {
    const params = new URLSearchParams()
    if (query) params.set('q', query)
    if (category !== 'All') params.set('category', category)
    if (level !== 'All') params.set('level', level)
    if (sort !== 'publishedAt_desc') params.set('sort', sort)
    if (page > 1) params.set('page', page.toString())
    router.push(`/courses?${params.toString()}`)
  }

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
              <Link href="/courses" className="text-sm font-medium text-primary">
                Browse Courses
              </Link>
              <Link href="/career-paths" className="text-sm font-medium transition-colors hover:text-primary">
                Career Paths
              </Link>
              <Link href="/dashboard/create-course" className="text-sm font-medium transition-colors hover:text-primary">
                Create Course
              </Link>
            </div>
          </div>
          <div className="flex items-center gap-4">
            <Link href="/auth/signin">
              <Button variant="ghost" size="sm">Sign In</Button>
            </Link>
            <Link href="/auth/signup">
              <Button size="sm">Get Started</Button>
            </Link>
          </div>
        </div>
      </nav>

      <main className="container mx-auto px-4 py-8">
        {/* Header */}
        <div className="mb-8">
          <h1 className="text-3xl font-bold">Explore Courses</h1>
          <p className="text-muted-foreground mt-1">
            Discover {mockCourses.length}+ courses taught by industry experts
          </p>
        </div>

        {/* Search & Filters */}
        <div className="mb-6">
          <div className="flex flex-col md:flex-row gap-4 mb-4">
            <div className="relative flex-1">
              <Search className="absolute left-3 top-1/2 -translate-y-1/2 h-4 w-4 text-muted-foreground" />
              <Input
                placeholder="Search courses, topics, instructors..."
                value={query}
                onChange={(e) => {
                  setQuery(e.target.value)
                  setPage(1)
                }}
                onKeyDown={(e) => e.key === 'Enter' && updateFilters()}
                className="pl-10"
              />
            </div>
            <Button
              variant="outline"
              onClick={() => setShowFilters(!showFilters)}
              className="md:hidden"
            >
              <Filter className="mr-2 h-4 w-4" />
              Filters
            </Button>
          </div>

          {showFilters && (
            <div className="flex flex-wrap gap-4 pb-4 border-b">
              <Select value={category} onValueChange={v => { setCategory(v); setPage(1); updateFilters(); }}>
                <SelectTrigger className="w-[180px]">
                  <SelectValue placeholder="Category" />
                </SelectTrigger>
                <SelectContent>
                  {categories.map(c => <SelectItem key={c} value={c}>{c}</SelectItem>)}
                </SelectContent>
              </Select>

              <Select value={level} onValueChange={v => { setLevel(v); setPage(1); updateFilters(); }}>
                <SelectTrigger className="w-[180px]">
                  <SelectValue placeholder="Level" />
                </SelectTrigger>
                <SelectContent>
                  {levels.map(l => <SelectItem key={l} value={l}>{l}</SelectItem>)}
                </SelectContent>
              </Select>

              <Select value={sort} onValueChange={v => { setSort(v); setPage(1); updateFilters(); }}>
                <SelectTrigger className="w-[200px]">
                  <SelectValue placeholder="Sort by" />
                </SelectTrigger>
                <SelectContent>
                  {sortOptions.map(o => <SelectItem key={o.value} value={o.value}>{o.label}</SelectItem>)}
                </SelectContent>
              </Select>
            </div>
          )}
        </div>

        {/* Results Count */}
        <div className="mb-4 flex items-center justify-between">
          <p className="text-sm text-muted-foreground">
            {sortedCourses.length} course{sortedCourses.length !== 1 ? 's' : ''} found
          </p>
        </div>

        {/* Course Grid */}
        <div className="grid gap-6 md:grid-cols-2 lg:grid-cols-3">
          {sortedCourses.map((course) => (
            <Link key={course.id} href={`/courses/${course.id}`} className="block">
              <Card className="transition-shadow hover:shadow-lg h-full flex flex-col group">
                <div className="relative aspect-video overflow-hidden rounded-t-lg">
                  <img
                    src={course.thumbnailUrl}
                    alt={course.title}
                    className="w-full h-full object-cover group-hover:scale-105 transition-transform duration-300"
                  />
                  <div className="absolute top-3 left-3 right-3 flex justify-between">
                    <Badge variant="secondary">{course.category}</Badge>
                    <Badge variant={course.level === 'BEGINNER' ? 'success' : course.level === 'INTERMEDIATE' ? 'warning' : 'destructive'}>
                      {course.level}
                    </Badge>
                  </div>
                  <div className="absolute bottom-0 left-0 right-0 p-3 bg-gradient-to-t from-black/80 to-transparent">
                    <div className="flex items-center justify-between text-sm text-white/80">
                      <span>{course.estimatedHours}h</span>
                      <span>{course.enrollmentCount.toLocaleString()} students</span>
                    </div>
                  </div>
                </div>
                <CardContent className="pt-4 flex-1 flex flex-col">
                  <h3 className="font-semibold line-clamp-2 mb-2 group-hover:text-primary transition-colors">
                    {course.title}
                  </h3>
                  <p className="text-sm text-muted-foreground line-clamp-2 mb-3 flex-1">
                    {course.description}
                  </p>
                  <div className="flex items-center gap-2 mb-3">
                    <div className="w-6 h-6 rounded-full bg-primary/10 flex items-center justify-center text-primary text-xs font-medium">
                      {course.instructor.name.charAt(0)}
                    </div>
                    <span className="text-sm text-muted-foreground">{course.instructor.name}</span>
                  </div>
                  <div className="flex items-center gap-3 mt-auto pt-3 border-t">
                    <div className="flex items-center gap-1 text-sm">
                      <span className="text-yellow-500">★</span>
                      <span className="font-medium">{course.rating}</span>
                      <span className="text-muted-foreground">({course.reviewCount})</span>
                    </div>
                    <div className="ml-auto font-bold text-lg">
                      {course.price === 0 ? 'Free' : `$${course.price}`}
                    </div>
                  </div>
                </CardContent>
              </Card>
            </Link>
          ))}
        </div>

        {sortedCourses.length === 0 && (
          <div className="text-center py-12">
            <Search className="mx-auto h-12 w-12 text-muted-foreground mb-4" />
            <h3 className="text-lg font-medium mb-2">No courses found</h3>
            <p className="text-muted-foreground">Try adjusting your search or filters</p>
          </div>
        )}

        {/* Pagination */}
        {sortedCourses.length > 9 && (
          <div className="mt-8 flex items-center justify-center gap-2">
            <Button
              variant="outline"
              size="sm"
              onClick={() => { setPage(p => Math.max(1, p - 1)); updateFilters(); }}
              disabled={page === 1}
            >
              <ChevronLeft className="h-4 w-4" />
            </Button>
            <span className="px-4 text-sm">Page {page}</span>
            <Button
              variant="outline"
              size="sm"
              onClick={() => { setPage(p => p + 1); updateFilters(); }}
            >
              <ChevronRight className="h-4 w-4" />
            </Button>
          </div>
        )}
      </main>
    </div>
  )
}