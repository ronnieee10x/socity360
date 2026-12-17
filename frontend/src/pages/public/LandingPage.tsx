import React, { useState } from 'react';
import { Link } from 'react-router-dom';
import {
  Shield,
  Building2,
  Users,
  ShieldCheck,
  Receipt,
  CalendarDays,
  Wrench,
  ArrowRight,
  CheckCircle2,
  Lock,
  Sparkles,
  BarChart3,
  Menu,
  X,
  ChevronRight,
  FileCheck2
} from 'lucide-react';

interface NavItem {
  label: string;
  href: string;
}

interface StatHighlight {
  value: string;
  label: string;
  accent?: boolean;
}

interface FeatureItem {
  title: string;
  description: string;
  icon: React.ComponentType<{ className?: string }>;
  tone: 'emerald' | 'teal';
}

interface RoleItem {
  eyebrow: string;
  title: string;
  description: string;
}

interface WorkflowStep {
  step: string;
  title: string;
  description: string;
}

interface SecurityPoint {
  title: string;
  description: string;
  icon: React.ComponentType<{ className?: string }>;
}

const NAV_LINKS: NavItem[] = [
  { label: 'Features', href: '#features' },
  { label: 'Roles', href: '#roles' },
  { label: 'How It Works', href: '#how-it-works' },
  { label: 'Security', href: '#security' }
];

const HERO_STATS: StatHighlight[] = [
  { value: '100% Private', label: 'Isolated Workspace per Society' },
  { value: '6 Tailored Views', label: 'Built for Every Society Role', accent: true },
  { value: '< 2s Check-in', label: 'Fast QR & Guest Pass Entry' },
  { value: 'Role-Based', label: 'Strict Access & Audit Controls', accent: true }
];

const FEATURES: FeatureItem[] = [
  {
    title: 'High-Speed Gate Security',
    description:
      'Walk-in visitor registration, 6-digit pre-approved guest passes, delivery check-ins, and automatic visit duration tracking with built-in duplicate-entry prevention.',
    icon: Shield,
    tone: 'emerald'
  },
  {
    title: 'Automated Billing & Invoicing',
    description:
      'Monthly maintenance invoice generation, flat-wise dues ledgers, online payment tracking with instant PDF receipts, and downloadable financial reports.',
    icon: Receipt,
    tone: 'teal'
  },
  {
    title: 'Complaint & Maintenance Tracking',
    description:
      'End-to-end issue tracking from submission to resolution, with staff assignment, photo proof uploads, and real-time status updates.',
    icon: Wrench,
    tone: 'emerald'
  },
  {
    title: 'Smart Amenity Booking',
    description:
      'Real-time slot locking prevents double-bookings for community halls, tennis courts, and party lawns with automatic schedule verification.',
    icon: CalendarDays,
    tone: 'teal'
  },
  {
    title: 'Resident Onboarding & KYC',
    description:
      'Self-service join requests for owners and tenants with document verification queues, ensuring only verified residents access society services.',
    icon: Users,
    tone: 'emerald'
  },
  {
    title: 'Operational Analytics',
    description:
      'Interactive dashboards for collection rates, average resolution time, occupancy ratios, and visitor footfall trends tailored to each role.',
    icon: BarChart3,
    tone: 'teal'
  }
];

const ROLES: RoleItem[] = [
  {
    eyebrow: 'Society Leadership',
    title: 'Society Admin',
    description:
      'Configures buildings, wings, and flats, approves resident KYC, assigns maintenance staff, and runs billing.'
  },
  {
    eyebrow: 'Executive Oversight',
    title: 'Committee Member',
    description:
      'Monitors financial collections, audits outstanding dues ledgers, and reviews community complaints.'
  },
  {
    eyebrow: 'Property Owner',
    title: 'Flat Owner',
    description:
      'Pays maintenance dues, issues pre-approved guest passes, participates in society polls, and logs complaints.'
  },
  {
    eyebrow: 'Residing Resident',
    title: 'Resident Tenant',
    description:
      'Approves walk-in visitors in real time, reserves amenities, submits maintenance tickets, and views notices.'
  },
  {
    eyebrow: 'Gate Security',
    title: 'Security Guard',
    description:
      'High-contrast console to verify 6-digit visitor passes, register walk-ins, log deliveries, and record exit timestamps.'
  },
  {
    eyebrow: 'Facility Operations',
    title: 'Maintenance Staff',
    description:
      'Mobile-friendly task queue to update ticket status, upload resolution notes, and complete work orders.'
  }
];

const WORKFLOW_STEPS: WorkflowStep[] = [
  {
    step: '01',
    title: 'Application Submitted',
    description: 'Representative enters society details, registration certificate, and flat counts.'
  },
  {
    step: '02',
    title: 'Quick Verification',
    description: 'Our team verifies your society registration details and activates your dedicated workspace.'
  },
  {
    step: '03',
    title: 'Property Setup',
    description: 'Society Admin configures towers, wings, floors, and registers flats.'
  },
  {
    step: '04',
    title: 'Resident KYC & Live',
    description: 'Residents join and are verified; smart gate and billing operations begin immediately.'
  }
];

const SECURITY_POINTS: SecurityPoint[] = [
  {
    title: 'Dedicated Society Workspaces',
    description:
      "Every residential society's data—residents, financials, and visitor logs—is strictly isolated from other communities.",
    icon: Building2
  },
  {
    title: 'Role-Based Access Control',
    description:
      'Residents, guards, staff, and committee members only see and act on data permitted for their role.',
    icon: ShieldCheck
  },
  {
    title: 'Complete Audit Trail',
    description:
      'Key financial, onboarding, and security actions are logged for full committee transparency.',
    icon: FileCheck2
  },
  {
    title: 'Encrypted Connections',
    description:
      'All resident and society data is protected in transit using industry-standard HTTPS/TLS encryption.',
    icon: Lock
  }
];

export const LandingPage: React.FC = () => {
  const [mobileMenuOpen, setMobileMenuOpen] = useState(false);

  const scrollToTop = () => {
    window.scrollTo({ top: 0, behavior: 'smooth' });
    setMobileMenuOpen(false);
  };

  const scrollToSection = (e: React.MouseEvent<HTMLAnchorElement>, href: string) => {
    const target = document.querySelector(href);
    if (target) {
      e.preventDefault();
      target.scrollIntoView({ behavior: 'smooth' });
      window.history.replaceState(null, '', href);
    }
    setMobileMenuOpen(false);
  };

  return (
    <div id="top" className="min-h-screen bg-slate-950 text-slate-100 flex flex-col font-sans selection:bg-emerald-500 selection:text-emerald-950">
      {/* Top Navigation */}
      <header className="border-b border-slate-800/80 bg-slate-950/85 backdrop-blur-md sticky top-0 z-40">
        <div className="max-w-7xl mx-auto h-20 px-6 lg:px-12 grid grid-cols-2 md:grid-cols-3 items-center">
          {/* Brand Logo */}
          <div className="flex items-center justify-start">
            <a
              href="#top"
              onClick={(e) => {
                e.preventDefault();
                scrollToTop();
              }}
              aria-label="Society360 - Scroll to top"
              className="inline-flex items-center gap-3 group focus:outline-none focus-visible:ring-2 focus-visible:ring-emerald-400 rounded-xl"
            >
              <div className="w-10 h-10 rounded-xl bg-slate-900 border border-slate-800 group-hover:border-emerald-500/50 flex items-center justify-center text-emerald-400 font-black text-xl shadow-lg transition">
                360
              </div>
              <span className="font-extrabold text-xl text-white tracking-tight group-hover:text-emerald-300 transition">
                Society360
              </span>
            </a>
          </div>

          {/* Centered Desktop Nav Links */}
          <nav aria-label="Primary navigation" className="hidden md:flex items-center justify-center gap-7 text-sm font-medium text-slate-300">
            {NAV_LINKS.map((item) => (
              <a
                key={item.href}
                href={item.href}
                onClick={(e) => scrollToSection(e, item.href)}
                className="hover:text-emerald-400 transition whitespace-nowrap"
              >
                {item.label}
              </a>
            ))}
          </nav>

          {/* Desktop Action Buttons & Mobile Menu Toggle */}
          <div className="flex items-center justify-end gap-3">
            <Link
              to="/login"
              className="hidden md:inline-flex items-center justify-center px-4 py-2 rounded-xl border border-slate-700/80 text-sm font-semibold text-slate-200 hover:text-white hover:bg-slate-800/80 hover:border-slate-600 transition whitespace-nowrap"
            >
              Sign In
            </Link>
            <Link
              to="/register-society"
              className="hidden md:inline-flex items-center justify-center gap-1.5 px-4 py-2.5 rounded-xl bg-emerald-500 hover:bg-emerald-400 text-emerald-950 font-extrabold text-sm transition shadow-lg shadow-emerald-500/20 whitespace-nowrap"
            >
              <span>Onboard Your Society</span>
              <ArrowRight className="w-4 h-4 text-emerald-950" />
            </Link>

            <button
              type="button"
              onClick={() => setMobileMenuOpen((prev) => !prev)}
              aria-expanded={mobileMenuOpen}
              aria-label={mobileMenuOpen ? 'Close navigation menu' : 'Open navigation menu'}
              className="md:hidden inline-flex items-center justify-center p-2.5 rounded-xl bg-slate-900 border border-slate-800 text-slate-200 hover:text-white hover:border-slate-700 transition"
            >
              {mobileMenuOpen ? <X className="w-5 h-5" /> : <Menu className="w-5 h-5" />}
            </button>
          </div>
        </div>

        {/* Mobile Navigation Menu */}
        {mobileMenuOpen && (
          <div className="md:hidden border-t border-slate-800/80 bg-slate-950/95 px-6 py-5 space-y-4">
            <nav aria-label="Mobile navigation" className="flex flex-col space-y-1">
              {NAV_LINKS.map((item) => (
                <a
                  key={item.href}
                  href={item.href}
                  onClick={(e) => scrollToSection(e, item.href)}
                  className="px-3 py-2.5 rounded-lg text-sm font-medium text-slate-200 hover:text-emerald-400 hover:bg-slate-900 transition"
                >
                  {item.label}
                </a>
              ))}
            </nav>
            <div className="pt-3 border-t border-slate-800 flex flex-col gap-3">
              <Link
                to="/login"
                onClick={() => setMobileMenuOpen(false)}
                className="w-full px-4 py-2.5 rounded-xl border border-slate-700 text-center text-sm font-semibold text-slate-200 hover:text-white hover:bg-slate-900 transition"
              >
                Sign In
              </Link>
              <Link
                to="/register-society"
                onClick={() => setMobileMenuOpen(false)}
                className="w-full px-4 py-2.5 rounded-xl bg-emerald-500 hover:bg-emerald-400 text-emerald-950 font-extrabold text-sm transition flex items-center justify-center gap-1.5"
              >
                <span>Onboard Your Society</span>
                <ArrowRight className="w-4 h-4 text-emerald-950" />
              </Link>
            </div>
          </div>
        )}
      </header>

      {/* Hero Section */}
      <section className="relative pt-20 pb-16 lg:pt-24 lg:pb-20 px-6 lg:px-12 max-w-7xl mx-auto w-full text-center overflow-hidden">
        <div className="absolute top-1/2 left-1/2 -translate-x-1/2 -translate-y-1/2 w-[800px] h-[400px] bg-emerald-500/10 blur-[140px] rounded-full pointer-events-none"></div>

        <div className="relative z-10">
          <div className="inline-flex items-center gap-2 px-3.5 py-1.5 rounded-full bg-slate-900 border border-slate-800 text-xs sm:text-sm font-medium text-slate-200 mb-8 shadow-sm">
            <Sparkles className="w-4 h-4 text-emerald-400 shrink-0" />
            <span>All-in-One Digital Platform for Gated Communities</span>
          </div>

          <h1 className="text-4xl sm:text-6xl lg:text-7xl font-black tracking-tight text-white max-w-5xl mx-auto leading-[1.1]">
            One Platform. <br />
            <span className="text-transparent bg-clip-text bg-gradient-to-r from-emerald-400 to-teal-300">
              Every Society.
            </span>{' '}
            Smarter Living.
          </h1>

          <p className="mt-6 text-base sm:text-xl text-slate-300 max-w-3xl mx-auto font-normal leading-relaxed">
            Society360 streamlines daily operations for gated communities—fast gate security, automated maintenance billing, verified resident onboarding, and transparent society governance in one place.
          </p>

          <div className="mt-10 flex flex-col sm:flex-row items-center justify-center gap-4">
            <Link
              to="/register-society"
              className="w-full sm:w-auto px-8 py-3.5 rounded-xl bg-emerald-500 hover:bg-emerald-400 text-emerald-950 font-extrabold text-sm transition shadow-xl shadow-emerald-500/20 flex items-center justify-center gap-2"
            >
              <Building2 className="w-4 h-4 text-emerald-950" />
              <span>Onboard Your Society</span>
              <ArrowRight className="w-4 h-4 text-emerald-950" />
            </Link>
            <Link
              to="/login"
              className="w-full sm:w-auto px-8 py-3.5 rounded-xl bg-slate-900 hover:bg-slate-800 border border-slate-700 text-slate-100 font-bold text-sm transition flex items-center justify-center gap-2"
            >
              <span>Sign In</span>
            </Link>
          </div>

          {/* Hero Metric Highlights */}
          <div className="mt-14 grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-4 gap-5 text-left">
            {HERO_STATS.map((stat) => (
              <div
                key={stat.value}
                className="p-5 rounded-2xl bg-slate-900/60 border border-slate-800/90 flex flex-col justify-between h-full"
              >
                <p className={`text-xl sm:text-2xl font-black tracking-tight ${stat.accent ? 'text-emerald-400' : 'text-white'}`}>
                  {stat.value}
                </p>
                <p className="text-sm text-slate-300 mt-1.5 leading-snug">{stat.label}</p>
              </div>
            ))}
          </div>
        </div>
      </section>

      {/* Capabilities / Features Grid */}
      <section id="features" className="scroll-mt-20 py-16 lg:py-20 px-6 lg:px-12 max-w-7xl mx-auto w-full border-t border-slate-800/80">
        <div className="text-center max-w-3xl mx-auto mb-12">
          <h2 className="text-xs font-bold text-emerald-400 uppercase tracking-widest mb-2">Capabilities</h2>
          <p className="text-3xl sm:text-4xl font-extrabold text-white tracking-tight">
            Engineered for Modern Residential Communities
          </p>
          <p className="text-slate-300 text-sm sm:text-base mt-3 leading-relaxed">
            Replace chaotic WhatsApp groups and paper registers with one organized platform.
          </p>
        </div>

        <div className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-3 gap-6">
          {FEATURES.map((feature) => {
            const Icon = feature.icon;
            const badgeStyle =
              feature.tone === 'emerald'
                ? 'bg-emerald-500/10 border-emerald-500/20 text-emerald-400'
                : 'bg-teal-500/10 border-teal-500/20 text-teal-300';

            return (
              <div
                key={feature.title}
                className="p-6 rounded-2xl bg-slate-900/60 border border-slate-800 hover:border-slate-700 transition flex flex-col h-full"
              >
                <div className={`w-12 h-12 rounded-xl border flex items-center justify-center mb-5 shrink-0 ${badgeStyle}`}>
                  <Icon className="w-6 h-6" />
                </div>
                <h3 className="text-lg font-bold text-white mb-2.5">{feature.title}</h3>
                <p className="text-sm text-slate-300 leading-relaxed">{feature.description}</p>
              </div>
            );
          })}
        </div>
      </section>

      {/* Roles Showcase */}
      <section id="roles" className="scroll-mt-20 py-16 lg:py-20 px-6 lg:px-12 bg-slate-900/40 border-y border-slate-800/80">
        <div className="max-w-7xl mx-auto">
          <div className="text-center max-w-3xl mx-auto mb-12">
            <h2 className="text-xs font-bold text-emerald-400 uppercase tracking-widest mb-2">
              BUILT FOR EVERYONE
            </h2>
            <p className="text-3xl sm:text-4xl font-extrabold text-white tracking-tight">
              Dedicated Views for Every Role
            </p>
            <p className="text-slate-300 text-sm sm:text-base mt-3 leading-relaxed">
              Every member logs into a clean, focused workspace with only the tools and information they need.
            </p>
          </div>

          <div className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-3 gap-6">
            {ROLES.map((role) => (
              <div
                key={role.title}
                className="p-6 rounded-2xl bg-slate-900 border border-slate-800 hover:border-slate-700 transition flex flex-col h-full"
              >
                <span className="text-xs font-bold uppercase tracking-wider text-emerald-400">
                  {role.eyebrow}
                </span>
                <h3 className="text-lg font-bold text-white mt-1.5">{role.title}</h3>
                <p className="text-sm text-slate-300 mt-2.5 leading-relaxed">{role.description}</p>
              </div>
            ))}
          </div>
        </div>
      </section>

      {/* Onboarding Workflow */}
      <section id="how-it-works" className="scroll-mt-20 py-16 lg:py-20 px-6 lg:px-12 max-w-7xl mx-auto w-full">
        <div className="text-center max-w-3xl mx-auto mb-12">
          <h2 className="text-xs font-bold text-emerald-400 uppercase tracking-widest mb-2">Workflow</h2>
          <p className="text-3xl sm:text-4xl font-extrabold text-white tracking-tight">
            How Society Onboarding Works
          </p>
        </div>

        <div className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-4 gap-6">
          {WORKFLOW_STEPS.map((item, idx) => (
            <div key={item.step} className="relative flex flex-col h-full">
              <div className="p-6 rounded-2xl bg-slate-900 border border-slate-800 flex flex-col h-full relative z-10">
                <div className="flex items-center justify-between mb-3">
                  <span className="inline-flex items-center justify-center px-2.5 py-1 rounded-lg bg-emerald-500/10 border border-emerald-500/25 text-lg font-black text-emerald-400">
                    {item.step}
                  </span>
                </div>
                <h3 className="text-base font-bold text-white">{item.title}</h3>
                <p className="text-sm text-slate-300 mt-2 leading-relaxed">{item.description}</p>
              </div>

              {idx < WORKFLOW_STEPS.length - 1 && (
                <div
                  aria-hidden="true"
                  className="hidden lg:flex items-center justify-center absolute top-10 -right-6 w-6 z-20"
                >
                  <div className="w-full h-px bg-emerald-500/40 relative flex items-center justify-center">
                    <ChevronRight className="w-4 h-4 text-emerald-400 bg-slate-950 rounded-full" />
                  </div>
                </div>
              )}
            </div>
          ))}
        </div>
      </section>

      {/* Enterprise-Grade Privacy & Security */}
      <section id="security" className="scroll-mt-20 py-16 lg:py-20 px-6 lg:px-12 bg-slate-900/40 border-y border-slate-800/80">
        <div className="max-w-6xl mx-auto">
          <div className="text-center max-w-3xl mx-auto mb-12">
            <div className="inline-flex items-center justify-center w-12 h-12 rounded-2xl bg-emerald-500/10 border border-emerald-500/20 text-emerald-400 mb-4">
              <Lock className="w-6 h-6" />
            </div>
            <h2 className="text-3xl sm:text-4xl font-extrabold text-white tracking-tight">
              Enterprise-Grade Privacy &amp; Security
            </h2>
            <p className="text-slate-300 text-sm sm:text-base mt-3 leading-relaxed">
              Designed to keep every residential community&apos;s records private, compliant, and transparent.
            </p>
          </div>

          <div className="grid grid-cols-1 md:grid-cols-2 gap-6">
            {SECURITY_POINTS.map((point) => {
              const Icon = point.icon;
              return (
                <div
                  key={point.title}
                  className="p-6 rounded-2xl bg-slate-900 border border-slate-800 flex items-start gap-4 h-full"
                >
                  <div className="w-10 h-10 rounded-xl bg-emerald-500/10 border border-emerald-500/20 flex items-center justify-center text-emerald-400 shrink-0 mt-0.5">
                    <Icon className="w-5 h-5" />
                  </div>
                  <div>
                    <h3 className="text-base font-bold text-white flex items-center gap-2">
                      <span>{point.title}</span>
                      <CheckCircle2 className="w-4 h-4 text-emerald-400 shrink-0" />
                    </h3>
                    <p className="text-sm text-slate-300 mt-1.5 leading-relaxed">{point.description}</p>
                  </div>
                </div>
              );
            })}
          </div>
        </div>
      </section>

      {/* Final Call to Action Banner */}
      <section className="py-16 lg:py-20 px-6 lg:px-12 max-w-6xl mx-auto w-full">
        <div className="rounded-3xl bg-gradient-to-br from-slate-900 via-slate-900 to-emerald-950/40 border border-slate-800 p-8 sm:p-12 text-center shadow-2xl">
          <h2 className="text-3xl sm:text-4xl font-extrabold text-white tracking-tight">
            Ready to modernize your residential society?
          </h2>
          <p className="mt-4 text-sm sm:text-base text-slate-300 max-w-2xl mx-auto leading-relaxed">
            Join residential communities moving away from paper registers and scattered spreadsheets to one organized platform.
          </p>
          <div className="mt-8 flex flex-col sm:flex-row items-center justify-center gap-4">
            <Link
              to="/register-society"
              className="w-full sm:w-auto px-8 py-3.5 rounded-xl bg-emerald-500 hover:bg-emerald-400 text-emerald-950 font-extrabold text-sm transition shadow-xl shadow-emerald-500/20 flex items-center justify-center gap-2"
            >
              <span>Onboard Your Society</span>
              <ArrowRight className="w-4 h-4 text-emerald-950" />
            </Link>
            <Link
              to="/login"
              className="w-full sm:w-auto px-8 py-3.5 rounded-xl bg-slate-950 hover:bg-slate-800 border border-slate-700 text-slate-100 font-bold text-sm transition flex items-center justify-center"
            >
              Sign In
            </Link>
          </div>
        </div>
      </section>

      {/* Footer */}
      <footer className="mt-auto border-t border-slate-800/80 bg-slate-950 py-10 px-6 lg:px-12">
        <div className="max-w-7xl mx-auto flex flex-col md:flex-row items-start md:items-center justify-between gap-8">
          <div className="space-y-2">
            <a
              href="#top"
              onClick={(e) => {
                e.preventDefault();
                scrollToTop();
              }}
              className="inline-flex items-center gap-2.5 group"
            >
              <div className="w-9 h-9 rounded-xl bg-slate-900 border border-slate-800 flex items-center justify-center text-emerald-400 font-black text-base">
                360
              </div>
              <span className="font-extrabold text-lg text-white tracking-tight group-hover:text-emerald-300 transition">
                Society360
              </span>
            </a>
            <p className="text-sm text-slate-400">
              One Platform. Every Society. Smarter Living.
            </p>
          </div>

          <nav aria-label="Footer navigation" className="flex flex-wrap items-center gap-x-6 gap-y-2 text-sm text-slate-300">
            {NAV_LINKS.map((item) => (
              <a
                key={item.href}
                href={item.href}
                onClick={(e) => scrollToSection(e, item.href)}
                className="hover:text-emerald-400 transition"
              >
                {item.label}
              </a>
            ))}
            <Link to="/login" className="hover:text-emerald-400 transition">
              Sign In
            </Link>
            <Link to="/register-society" className="text-emerald-400 hover:text-emerald-300 font-semibold transition">
              Onboard Your Society
            </Link>
          </nav>
        </div>

        <div className="max-w-7xl mx-auto mt-8 pt-6 border-t border-slate-900 flex flex-col sm:flex-row items-center justify-between gap-3 text-xs sm:text-sm text-slate-400">
          <p>© {new Date().getFullYear()} Society360. All rights reserved.</p>
          <p>Built for modern residential communities.</p>
        </div>
      </footer>
    </div>
  );
};
