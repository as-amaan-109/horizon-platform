import Link from 'next/link'
import { Button } from '@/components/ui/button'
import { Card, CardContent, CardDescription, CardFooter, CardHeader, CardTitle } from '@/components/ui/card'
import { ArrowRight, BookOpen, Users, Zap, Brain, Trophy } from 'lucide-react'

const features = [
  {
    icon: Brain,
    title: 'AI-Powered Content',
    description: 'Generate courses, chapters, and assessments with state-of-the-art AI models.',
  },
  {
    icon: BookOpen,
    title: 'Rich Course Builder',
    description: 'Create interactive courses with videos, quizzes, code exercises, and markdown.',
  },
  {
    icon: Users,
    title: 'Collaborative Learning',
    description: 'Fork courses, submit merge requests, and learn together with the community.',
  },
  {
    icon: Zap,
    title: 'Real-time Progress',
    description: 'Track your learning journey with detailed analytics and personalized recommendations.',
  },
  {
    icon: Trophy,
    title: 'Verified Certificates',
    description: 'Earn blockchain-verified certificates that prove your skills to employers.',
  },
  {
    icon: ArrowRight,
    title: 'Career Pathways',
    description: 'Get AI-generated career roadmaps tailored to your goals and background.',
  },
]

const stats = [
  { value: '10,000+', label: 'Active Learners' },
  { value: '500+', label: 'Courses Published' },
  { value: '50+', label: 'Expert Instructors' },
  { value: '95%', label: 'Completion Rate' },
]

export default function HomePage() {
  return (
    <div className="min-h-screen bg-background">
      {/* Navigation */}
      <nav className="border-b bg-background/95 backdrop-blur supports-[backdrop-filter]:bg-background/60 sticky top-0 z-50">
        <div className="container mx-auto flex h-16 items-center justify-between px-4">
          <div className="flex items-center gap-8">
            <Link href="/" className="flex items-center gap-2 font-bold text-xl">
              <Brain className="h-8 w-8 text-primary" />
              <span>Horizon</span>
            </Link>
            <div className="hidden md:flex items-center gap-6">
              <Link href="/courses" className="text-sm font-medium transition-colors hover:text-primary">
                Courses
              </Link>
              <Link href="/career-paths" className="text-sm font-medium transition-colors hover:text-primary">
                Career Paths
              </Link>
              <Link href="/pricing" className="text-sm font-medium transition-colors hover:text-primary">
                Pricing
              </Link>
            </div>
          </div>
          <div className="flex items-center gap-4">
            <Link href="/auth/signin">
              <Button variant="ghost" size="sm">
                Sign In
              </Button>
            </Link>
            <Link href="/auth/signup">
              <Button size="sm">Get Started</Button>
            </Link>
          </div>
        </div>
      </nav>

      {/* Hero Section */}
      <section className="relative py-20 lg:py-32 overflow-hidden">
        <div className="container mx-auto px-4">
          <div className="mx-auto max-w-3xl text-center">
            <div className="inline-flex items-center gap-2 rounded-full bg-primary/10 px-3 py-1 text-sm font-medium text-primary mb-6">
              <Zap className="h-4 w-4" />
              <span>Now with AI Course Generation</span>
            </div>
            <h1 className="mb-6 text-4xl font-bold tracking-tight sm:text-6xl">
              Learn Without{' '}
              <span className="bg-gradient-to-r from-primary to-blue-600 bg-clip-text text-transparent">
                Limits
              </span>
            </h1>
            <p className="mb-8 text-lg text-muted-foreground sm:text-xl max-w-2xl mx-auto">
              The AI-powered platform for creating, sharing, and mastering courses.
              From beginner to expert — your learning journey starts here.
            </p>
            <div className="flex flex-col sm:flex-row items-center justify-center gap-4">
              <Link href="/auth/signup">
                <Button size="lg" className="gap-2 w-full sm:w-auto">
                  Start Learning Free
                  <ArrowRight className="h-4 w-4" />
                </Button>
              </Link>
              <Link href="/courses">
                <Button size="lg" variant="outline" className="w-full sm:w-auto">
                  Browse Courses
                </Button>
              </Link>
            </div>
          </div>

          {/* Stats */}
          <div className="mt-16 grid grid-cols-2 md:grid-cols-4 gap-8">
            {stats.map((stat) => (
              <div key={stat.label} className="text-center">
                <div className="text-3xl font-bold text-primary sm:text-4xl">{stat.value}</div>
                <div className="text-sm text-muted-foreground">{stat.label}</div>
              </div>
            ))}
          </div>
        </div>

        {/* Background decoration */}
        <div className="absolute inset-0 -z-10 overflow-hidden">
          <div className="absolute top-1/4 left-1/4 w-96 h-96 rounded-full bg-primary/10 blur-3xl" />
          <div className="absolute bottom-1/4 right-1/4 w-96 h-96 rounded-full bg-blue-600/10 blur-3xl" />
        </div>
      </section>

      {/* Features */}
      <section className="py-20 bg-muted/30">
        <div className="container mx-auto px-4">
          <div className="mx-auto max-w-2xl text-center mb-16">
            <h2 className="mb-4 text-3xl font-bold tracking-tight sm:text-4xl">
              Everything you need to{' '}
              <span className="text-primary">succeed</span>
            </h2>
            <p className="text-muted-foreground text-lg">
              Powerful features designed for modern learning experiences.
            </p>
          </div>

          <div className="grid md:grid-cols-2 lg:grid-cols-3 gap-6">
            {features.map((feature) => (
              <Card key={feature.title} className="transition-shadow hover:shadow-lg">
                <CardHeader>
                  <div className="mb-3 inline-flex h-12 w-12 items-center justify-center rounded-lg bg-primary/10 text-primary">
                    <feature.icon className="h-6 w-6" />
                  </div>
                  <CardTitle>{feature.title}</CardTitle>
                  <CardDescription>{feature.description}</CardDescription>
                </CardHeader>
              </Card>
            ))}
          </div>
        </div>
      </section>

      {/* CTA */}
      <section className="py-20">
        <div className="container mx-auto px-4">
          <Card className="bg-primary text-primary-foreground">
            <CardContent className="py-12 px-6 text-center sm:py-16">
              <h2 className="mb-4 text-3xl font-bold sm:text-4xl">
                Ready to start your journey?
              </h2>
              <p className="mb-6 text-lg text-primary-foreground/80 max-w-2xl mx-auto">
                Join thousands of learners already growing with Horizon. Free to start, no credit card required.
              </p>
              <Link href="/auth/signup">
                <Button size="lg" variant="secondary" className="gap-2">
                  Create Free Account
                  <ArrowRight className="h-4 w-4" />
                </Button>
              </Link>
            </CardContent>
          </Card>
        </div>
      </section>

      {/* Footer */}
      <footer className="border-t py-12 bg-muted/30">
        <div className="container mx-auto px-4">
          <div className="grid gap-8 md:grid-cols-4">
            <div>
              <Link href="/" className="flex items-center gap-2 font-bold text-xl">
                <Brain className="h-8 w-8 text-primary" />
                <span>Horizon</span>
              </Link>
              <p className="mt-4 text-sm text-muted-foreground max-w-xs">
                AI-powered course management platform for creating, sharing, and learning without limits.
              </p>
            </div>
            <div>
              <h4 className="font-semibold mb-4">Product</h4>
              <ul className="space-y-2 text-sm text-muted-foreground">
                <li><Link href="/courses" className="hover:text-primary">Courses</Link></li>
                <li><Link href="/career-paths" className="hover:text-primary">Career Paths</Link></li>
                <li><Link href="/pricing" className="hover:text-primary">Pricing</Link></li>
                <li><Link href="/docs" className="hover:text-primary">Documentation</Link></li>
              </ul>
            </div>
            <div>
              <h4 className="font-semibold mb-4">Company</h4>
              <ul className="space-y-2 text-sm text-muted-foreground">
                <li><Link href="/about" className="hover:text-primary">About</Link></li>
                <li><Link href="/blog" className="hover:text-primary">Blog</Link></li>
                <li><Link href="/careers" className="hover:text-primary">Careers</Link></li>
                <li><Link href="/contact" className="hover:text-primary">Contact</Link></li>
              </ul>
            </div>
            <div>
              <h4 className="font-semibold mb-4">Legal</h4>
              <ul className="space-y-2 text-sm text-muted-foreground">
                <li><Link href="/privacy" className="hover:text-primary">Privacy Policy</Link></li>
                <li><Link href="/terms" className="hover:text-primary">Terms of Service</Link></li>
                <li><Link href="/cookies" className="hover:text-primary">Cookie Policy</Link></li>
              </ul>
            </div>
          </div>
          <div className="mt-8 border-t pt-8 text-center text-sm text-muted-foreground">
            © {new Date().getFullYear()} Horizon. All rights reserved.
          </div>
        </div>
      </footer>
    </div>
  )
}