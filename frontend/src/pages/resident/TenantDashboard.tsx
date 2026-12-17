import React, { useEffect, useState } from 'react';
import { Link } from 'react-router-dom';
import { useAuth } from '../../context/AuthContext';
import { useToast } from '../../context/ToastContext';
import { ResidentOnboardingView } from '../../components/resident/ResidentOnboardingView';
import api from '../../services/api';
import {
  Home,
  DoorOpen,
  Wrench,
  CalendarDays,
  Bell,
  CheckCircle2,
  XCircle,
  ArrowRight,
  ShieldAlert
} from 'lucide-react';

export const TenantDashboard: React.FC = () => {
  const { user, refreshSession } = useAuth();
  const { showToast } = useToast();

  const [occupancy, setOccupancy] = useState<any>(null);
  const [pendingVisitors, setPendingVisitors] = useState<any[]>([]);
  const [visitors, setVisitors] = useState<any[]>([]);
  const [complaints, setComplaints] = useState<any[]>([]);
  const [bookings, setBookings] = useState<any[]>([]);
  const [notices, setNotices] = useState<any[]>([]);
  const [loading, setLoading] = useState(true);

  const isPendingVerification = !user || user.status === 'PENDING_VERIFICATION';

  const loadTenantPortal = async () => {
    try {
      setLoading(true);
      const [occRes, pendRes, visRes, compRes, bookRes, noticeRes] = await Promise.all([
        api.get('/residents/my-occupancy').catch(() => ({ data: { data: null } })),
        api.get('/visitors/pending-approvals').catch(() => ({ data: { data: [] } })),
        api.get('/visitors/my-visitors').catch(() => ({ data: { data: [] } })),
        api.get('/complaints/my').catch(() => ({ data: { data: [] } })),
        api.get('/facilities/bookings/my').catch(() => ({ data: { data: [] } })),
        api.get('/notices').catch(() => ({ data: { data: [] } })),
      ]);

      setOccupancy(occRes.data?.data || null);
      setPendingVisitors(pendRes.data?.data || []);
      setVisitors(visRes.data?.data || []);
      setComplaints(compRes.data?.data || []);
      setBookings(bookRes.data?.data || []);
      setNotices((noticeRes.data?.data || []).slice(0, 3));
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    if (!isPendingVerification) {
      loadTenantPortal();
    } else {
      refreshSession().then((fresh) => {
        if (fresh && fresh.status === 'ACTIVE') {
          loadTenantPortal();
        } else {
          setLoading(false);
        }
      });
    }
  }, [isPendingVerification]);

  const handleVisitorDecision = async (visitorId: string, decision: 'APPROVED' | 'REJECTED') => {
    try {
      await api.post(`/visitors/${visitorId}/decision`, { decision });
      showToast('success', `Visitor request ${decision.toLowerCase()}.`);
      loadTenantPortal();
    } catch (err: any) {
      showToast('error', err.response?.data?.message || 'Failed to update visitor decision.');
    }
  };

  if (isPendingVerification) {
    return <ResidentOnboardingView onVerified={loadTenantPortal} />;
  }

  if (loading) {
    return (
      <div className="flex justify-center py-20">
        <div className="w-8 h-8 border-4 border-emerald-500 border-t-transparent rounded-full animate-spin" />
      </div>
    );
  }

  return (
    <div className="space-y-6">
      {/* Banner */}
      <div className="bg-gradient-to-r from-slate-900 via-slate-800 to-slate-900 rounded-2xl p-6 text-white border border-slate-800 shadow-sm flex flex-col md:flex-row justify-between items-start md:items-center gap-4">
        <div>
          <div className="inline-flex items-center gap-1.5 px-2.5 py-0.5 rounded-full bg-teal-500/10 border border-teal-500/20 text-teal-300 text-xs font-semibold mb-2">
            <Home className="w-3.5 h-3.5" />
            <span>Verified Resident Tenant</span>
          </div>
          <h2 className="text-xl font-bold tracking-tight">
            {occupancy ? `Flat ${occupancy.flatNumber} — ${occupancy.buildingName}` : 'Resident Tenant Portal'}
          </h2>
          <p className="text-slate-400 text-xs mt-1">
            {user?.societyName || 'Society360'} {occupancy?.wingName ? `• ${occupancy.wingName}` : ''}
          </p>
        </div>

        <div className="flex flex-wrap gap-2">
          <Link
            to="/resident/tenant/visitors"
            className="px-4 py-2 bg-emerald-500 hover:bg-emerald-600 font-bold text-xs rounded-xl transition flex items-center gap-1.5"
          >
            <DoorOpen className="w-3.5 h-3.5" />
            <span>Pre-Approve Guest</span>
          </Link>
          <Link
            to="/resident/tenant/complaints"
            className="px-4 py-2 bg-slate-800 hover:bg-slate-700 font-bold text-xs rounded-xl transition border border-slate-700 flex items-center gap-1.5"
          >
            <Wrench className="w-3.5 h-3.5" />
            <span>Report Issue</span>
          </Link>
        </div>
      </div>

      {/* Real-time Walk-In Visitor Approvals */}
      {pendingVisitors.length > 0 && (
        <div className="bg-amber-50 border border-amber-200 rounded-2xl p-5 space-y-3">
          <div className="flex items-center gap-2 text-amber-900 font-bold text-sm">
            <ShieldAlert className="w-5 h-5 text-amber-600" />
            <span>Walk-In Visitor Waiting at Main Gate ({pendingVisitors.length})</span>
          </div>
          <div className="grid grid-cols-1 md:grid-cols-2 gap-3">
            {pendingVisitors.map((v) => (
              <div key={v.id} className="bg-white rounded-xl border border-amber-200 p-4 flex items-center justify-between gap-3 text-xs">
                <div>
                  <p className="font-bold text-slate-900 text-sm">{v.visitorName}</p>
                  <p className="text-slate-500 font-mono">{v.phoneNumber} • {v.purpose}</p>
                </div>
                <div className="flex items-center gap-2 shrink-0">
                  <button
                    onClick={() => handleVisitorDecision(v.id, 'APPROVED')}
                    className="px-3 py-1.5 bg-emerald-500 hover:bg-emerald-600 text-white font-bold rounded-lg inline-flex items-center gap-1"
                  >
                    <CheckCircle2 className="w-3.5 h-3.5" /> Approve
                  </button>
                  <button
                    onClick={() => handleVisitorDecision(v.id, 'REJECTED')}
                    className="px-3 py-1.5 bg-rose-50 hover:bg-rose-100 text-rose-700 border border-rose-200 font-bold rounded-lg inline-flex items-center gap-1"
                  >
                    <XCircle className="w-3.5 h-3.5" /> Decline
                  </button>
                </div>
              </div>
            ))}
          </div>
        </div>
      )}

      {/* Metrics */}
      <div className="grid grid-cols-1 sm:grid-cols-3 gap-4">
        <div className="bg-white p-5 rounded-2xl border border-slate-200 shadow-sm">
          <div className="flex items-center justify-between text-slate-500 mb-2">
            <span className="text-xs font-semibold">Visitor Logs & Passes</span>
            <DoorOpen className="w-4 h-4 text-emerald-600" />
          </div>
          <div className="text-2xl font-black text-slate-900">{visitors.length}</div>
          <p className="text-[11px] text-slate-400 mt-1">
            {visitors.filter((v) => v.status === 'CHECKED_IN').length} currently inside
          </p>
        </div>

        <div className="bg-white p-5 rounded-2xl border border-slate-200 shadow-sm">
          <div className="flex items-center justify-between text-slate-500 mb-2">
            <span className="text-xs font-semibold">Maintenance Tickets</span>
            <Wrench className="w-4 h-4 text-indigo-600" />
          </div>
          <div className="text-2xl font-black text-slate-900">
            {complaints.filter((c) => c.status !== 'RESOLVED' && c.status !== 'CLOSED').length}
          </div>
          <p className="text-[11px] text-slate-400 mt-1">{complaints.length} total filed</p>
        </div>

        <div className="bg-white p-5 rounded-2xl border border-slate-200 shadow-sm">
          <div className="flex items-center justify-between text-slate-500 mb-2">
            <span className="text-xs font-semibold">Facility Reservations</span>
            <CalendarDays className="w-4 h-4 text-teal-600" />
          </div>
          <div className="text-2xl font-black text-slate-900">
            {bookings.filter((b) => b.status === 'CONFIRMED').length}
          </div>
          <p className="text-[11px] text-slate-400 mt-1">Confirmed amenity reservations</p>
        </div>
      </div>

      {/* Notices & Services */}
      <div className="grid grid-cols-1 lg:grid-cols-2 gap-6">
        <div className="bg-white rounded-2xl border border-slate-200 p-6 shadow-sm space-y-3">
          <div className="flex items-center justify-between">
            <h3 className="font-bold text-slate-900 text-sm flex items-center gap-2">
              <Bell className="w-4 h-4 text-emerald-600" />
              Society Bulletins
            </h3>
            <Link to="/resident/tenant/notices" className="text-xs font-bold text-emerald-600 hover:underline">
              View All
            </Link>
          </div>
          {notices.length === 0 ? (
            <p className="text-xs text-slate-400 py-6 text-center">No notices published yet.</p>
          ) : (
            <div className="space-y-2.5">
              {notices.map((n) => (
                <div key={n.id} className="p-3 rounded-xl bg-slate-50 border border-slate-200 text-xs">
                  <div className="flex justify-between items-center">
                    <span className="font-bold text-slate-900">{n.title}</span>
                    <span className="text-[10px] text-slate-400">{new Date(n.createdAt).toLocaleDateString()}</span>
                  </div>
                  <p className="text-slate-600 mt-1 line-clamp-2">{n.content}</p>
                </div>
              ))}
            </div>
          )}
        </div>

        <div className="bg-white rounded-2xl border border-slate-200 p-6 shadow-sm space-y-3">
          <h3 className="font-bold text-slate-900 text-sm">Tenant Actions</h3>
          <div className="grid grid-cols-1 sm:grid-cols-2 gap-3 text-xs">
            <Link to="/resident/tenant/visitors" className="p-3.5 rounded-xl border border-slate-200 hover:border-emerald-500/60 transition flex items-center justify-between">
              <span className="font-semibold text-slate-800">Manage Gate Passes</span>
              <ArrowRight className="w-4 h-4 text-emerald-600" />
            </Link>
            <Link to="/resident/tenant/complaints" className="p-3.5 rounded-xl border border-slate-200 hover:border-emerald-500/60 transition flex items-center justify-between">
              <span className="font-semibold text-slate-800">Submit Repair Request</span>
              <ArrowRight className="w-4 h-4 text-emerald-600" />
            </Link>
            <Link to="/resident/tenant/facilities" className="p-3.5 rounded-xl border border-slate-200 hover:border-emerald-500/60 transition flex items-center justify-between">
              <span className="font-semibold text-slate-800">Reserve Amenities</span>
              <ArrowRight className="w-4 h-4 text-emerald-600" />
            </Link>
            <Link to="/resident/tenant/notices" className="p-3.5 rounded-xl border border-slate-200 hover:border-emerald-500/60 transition flex items-center justify-between">
              <span className="font-semibold text-slate-800">Notices & Alerts</span>
              <ArrowRight className="w-4 h-4 text-emerald-600" />
            </Link>
          </div>
        </div>
      </div>
    </div>
  );
};
