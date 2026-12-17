import React, { useEffect, useState } from 'react';
import { Link } from 'react-router-dom';
import { useAuth } from '../../context/AuthContext';
import api from '../../services/api';
import {
  Receipt,
  Users,
  Wrench,
  CalendarDays,
  Bell,
  ArrowRight,
  Building2,
  TrendingUp,
  CheckCircle2,
  Flame
} from 'lucide-react';

export const CommitteeDashboard: React.FC = () => {
  const { user } = useAuth();
  const [finance, setFinance] = useState<any>({});
  const [complaintStats, setComplaintStats] = useState<any>({});
  const [pendingKycCount, setPendingKycCount] = useState(0);
  const [bookingsCount, setBookingsCount] = useState(0);
  const [notices, setNotices] = useState<any[]>([]);
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    const loadData = async () => {
      try {
        setLoading(true);
        const [finRes, compRes, kycRes, bookRes, noticeRes] = await Promise.all([
          api.get('/finance/summary').catch(() => ({ data: { data: {} } })),
          api.get('/complaints/stats').catch(() => ({ data: { data: {} } })),
          api.get('/residents/verification-queue?status=PENDING').catch(() => ({ data: { data: [] } })),
          api.get('/facilities/bookings').catch(() => ({ data: { data: [] } })),
          api.get('/notices').catch(() => ({ data: { data: [] } })),
        ]);
        setFinance(finRes.data?.data || {});
        setComplaintStats(compRes.data?.data || {});
        setPendingKycCount((kycRes.data?.data || []).length);
        setBookingsCount((bookRes.data?.data || []).filter((b: any) => b.status === 'CONFIRMED').length);
        setNotices((noticeRes.data?.data || []).slice(0, 3));
      } finally {
        setLoading(false);
      }
    };
    loadData();
  }, []);

  if (loading) {
    return (
      <div className="flex justify-center py-20">
        <div className="w-8 h-8 border-4 border-emerald-500 border-t-transparent rounded-full animate-spin" />
      </div>
    );
  }

  return (
    <div className="space-y-6">
      <div className="bg-gradient-to-r from-slate-900 via-slate-800 to-slate-900 rounded-2xl p-6 text-white border border-slate-800 shadow-sm flex flex-col md:flex-row justify-between items-start md:items-center gap-4">
        <div>
          <div className="inline-flex items-center gap-1.5 px-2.5 py-0.5 rounded-full bg-emerald-500/10 border border-emerald-500/20 text-emerald-400 text-xs font-semibold mb-2">
            <Building2 className="w-3.5 h-3.5" />
            <span>Management Committee Oversight</span>
          </div>
          <h2 className="text-xl font-bold tracking-tight">{user?.societyName || 'Society'} — Committee Portal</h2>
          <p className="text-slate-400 text-xs mt-1">Financial auditing, KYC verification oversight, complaint SLAs, and broadcasts</p>
        </div>
        <div className="flex flex-wrap gap-2">
          <Link
            to="/committee/finance"
            className="px-4 py-2 bg-emerald-500 hover:bg-emerald-600 font-bold text-xs rounded-xl transition flex items-center gap-1.5"
          >
            <Receipt className="w-3.5 h-3.5" />
            <span>Collections Ledger</span>
          </Link>
          <Link
            to="/committee/notices"
            className="px-4 py-2 bg-slate-800 hover:bg-slate-700 font-bold text-xs rounded-xl transition border border-slate-700 flex items-center gap-1.5"
          >
            <Bell className="w-3.5 h-3.5" />
            <span>Broadcast Circular</span>
          </Link>
        </div>
      </div>

      {/* KPI Metrics */}
      <div className="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-4 gap-4">
        <div className="bg-white p-5 rounded-2xl border border-slate-200 shadow-sm">
          <div className="flex items-center justify-between text-slate-500 mb-2">
            <span className="text-xs font-semibold">Collection Efficiency</span>
            <TrendingUp className="w-4 h-4 text-emerald-600" />
          </div>
          <div className="text-2xl font-black text-emerald-600">{finance.collectionPercentage ?? 0}%</div>
          <p className="text-[11px] text-slate-400 mt-1">
            ₹{Number(finance.totalCollected || 0).toLocaleString()} of ₹{Number(finance.totalBilled || 0).toLocaleString()} collected
          </p>
        </div>

        <div className="bg-white p-5 rounded-2xl border border-slate-200 shadow-sm">
          <div className="flex items-center justify-between text-slate-500 mb-2">
            <span className="text-xs font-semibold">Pending KYC Queue</span>
            <Users className="w-4 h-4 text-amber-500" />
          </div>
          <div className="text-2xl font-black text-amber-600">{pendingKycCount}</div>
          <p className="text-[11px] text-slate-400 mt-1">Residents awaiting flat verification</p>
        </div>

        <div className="bg-white p-5 rounded-2xl border border-slate-200 shadow-sm">
          <div className="flex items-center justify-between text-slate-500 mb-2">
            <span className="text-xs font-semibold">Active Complaints</span>
            <Wrench className="w-4 h-4 text-indigo-600" />
          </div>
          <div className="text-2xl font-black text-slate-900">
            {(complaintStats.submitted || 0) + (complaintStats.assigned || 0) + (complaintStats.inProgress || 0)}
          </div>
          <p className="text-[11px] text-slate-400 mt-1">
            {complaintStats.resolved || 0} resolved tickets
          </p>
        </div>

        <div className="bg-white p-5 rounded-2xl border border-slate-200 shadow-sm">
          <div className="flex items-center justify-between text-slate-500 mb-2">
            <span className="text-xs font-semibold">Facility Reservations</span>
            <CalendarDays className="w-4 h-4 text-teal-600" />
          </div>
          <div className="text-2xl font-black text-slate-900">{bookingsCount}</div>
          <p className="text-[11px] text-slate-400 mt-1">Confirmed amenity slots</p>
        </div>
      </div>

      {/* Quick Workflows & Recent Circulars */}
      <div className="grid grid-cols-1 lg:grid-cols-2 gap-6">
        <div className="bg-white rounded-2xl border border-slate-200 p-6 shadow-sm space-y-3">
          <h3 className="font-bold text-slate-900 text-sm">Governance Actions</h3>
          <div className="grid grid-cols-1 sm:grid-cols-2 gap-3 text-xs">
            <Link to="/committee/residents" className="p-3.5 rounded-xl border border-slate-200 hover:border-emerald-500/60 hover:bg-emerald-50/30 transition flex items-center justify-between">
              <span className="font-semibold text-slate-800">Review Resident KYC ({pendingKycCount})</span>
              <ArrowRight className="w-4 h-4 text-emerald-600" />
            </Link>
            <Link to="/committee/complaints" className="p-3.5 rounded-xl border border-slate-200 hover:border-emerald-500/60 hover:bg-emerald-50/30 transition flex items-center justify-between">
              <span className="font-semibold text-slate-800">Audit Complaints Queue</span>
              <ArrowRight className="w-4 h-4 text-emerald-600" />
            </Link>
            <Link to="/committee/finance" className="p-3.5 rounded-xl border border-slate-200 hover:border-emerald-500/60 hover:bg-emerald-50/30 transition flex items-center justify-between">
              <span className="font-semibold text-slate-800">Inspect Pending Dues</span>
              <ArrowRight className="w-4 h-4 text-emerald-600" />
            </Link>
            <Link to="/committee/facilities" className="p-3.5 rounded-xl border border-slate-200 hover:border-emerald-500/60 hover:bg-emerald-50/30 transition flex items-center justify-between">
              <span className="font-semibold text-slate-800">Amenity Schedule</span>
              <ArrowRight className="w-4 h-4 text-emerald-600" />
            </Link>
          </div>
        </div>

        <div className="bg-white rounded-2xl border border-slate-200 p-6 shadow-sm space-y-3">
          <div className="flex items-center justify-between">
            <h3 className="font-bold text-slate-900 text-sm">Recent Society Bulletins</h3>
            <Link to="/committee/notices" className="text-xs font-bold text-emerald-600 hover:underline">
              Manage Notices
            </Link>
          </div>
          {notices.length === 0 ? (
            <div className="py-6 text-center text-xs text-slate-400">
              <CheckCircle2 className="w-6 h-6 text-slate-300 mx-auto mb-1" />
              No official circulars published yet.
            </div>
          ) : (
            <div className="space-y-2.5">
              {notices.map((n) => (
                <div key={n.id} className="p-3 rounded-xl bg-slate-50 border border-slate-200 text-xs">
                  <div className="flex items-center justify-between">
                    <span className="font-bold text-slate-900 flex items-center gap-1.5">
                      {n.priority === 'URGENT' && <Flame className="w-3.5 h-3.5 text-rose-500" />}
                      {n.title}
                    </span>
                    <span className="text-[10px] font-semibold text-slate-400">
                      {new Date(n.createdAt).toLocaleDateString()}
                    </span>
                  </div>
                  <p className="text-slate-600 mt-1 line-clamp-2">{n.content}</p>
                </div>
              ))}
            </div>
          )}
        </div>
      </div>
    </div>
  );
};
