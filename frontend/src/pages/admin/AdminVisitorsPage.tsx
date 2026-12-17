import React, { useEffect, useState } from 'react';
import api from '../../services/api';
import { VisitorEntryResponseDto } from '../../types';
import { ShieldAlert, Search, DoorOpen, Clock, CheckCircle2 } from 'lucide-react';

export const AdminVisitorsPage: React.FC = () => {
  const [visitors, setVisitors] = useState<VisitorEntryResponseDto[]>([]);
  const [statusFilter, setStatusFilter] = useState<string>('ALL');
  const [search, setSearch] = useState('');
  const [loading, setLoading] = useState(true);

  const loadVisitors = async () => {
    try {
      setLoading(true);
      const res = await api.get('/visitors/history');
      setVisitors(res.data?.data || []);
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    loadVisitors();
  }, []);

  const filtered = visitors
    .filter((v) => (statusFilter === 'ALL' ? true : v.status === statusFilter))
    .filter((v) => {
      const q = search.toLowerCase();
      return (
        v.visitorName.toLowerCase().includes(q) ||
        v.phoneNumber.toLowerCase().includes(q) ||
        (v.flatNumber && v.flatNumber.toLowerCase().includes(q))
      );
    });

  const activeCount = visitors.filter((v) => v.status === 'CHECKED_IN').length;
  const pendingCount = visitors.filter((v) => v.status === 'PENDING_APPROVAL').length;

  return (
    <div className="space-y-6">
      <div className="bg-white p-6 rounded-2xl border border-slate-200 shadow-sm flex flex-col sm:flex-row sm:items-center justify-between gap-4">
        <div>
          <h2 className="text-xl font-bold text-slate-900 flex items-center gap-2">
            <ShieldAlert className="w-5 h-5 text-emerald-600" />
            Society Perimeter Visitor Logs
          </h2>
          <p className="text-xs text-slate-500 mt-1">Real-time entry/exit audit log across all gates and flats</p>
        </div>

        <div className="flex gap-3 text-xs">
          <div className="px-3.5 py-2 rounded-xl bg-emerald-50 border border-emerald-200 text-emerald-800 font-bold flex items-center gap-1.5">
            <DoorOpen className="w-4 h-4" /> {activeCount} Inside Now
          </div>
          <div className="px-3.5 py-2 rounded-xl bg-amber-50 border border-amber-200 text-amber-800 font-bold flex items-center gap-1.5">
            <Clock className="w-4 h-4" /> {pendingCount} Pending Approval
          </div>
        </div>
      </div>

      <div className="bg-white p-4 rounded-2xl border border-slate-200 shadow-sm flex flex-col sm:flex-row items-center justify-between gap-3">
        <div className="flex flex-wrap gap-2">
          {['ALL', 'CHECKED_IN', 'CHECKED_OUT', 'APPROVED', 'PENDING_APPROVAL', 'REJECTED'].map((st) => (
            <button
              key={st}
              onClick={() => setStatusFilter(st)}
              className={`px-3 py-1.5 rounded-lg text-xs font-semibold transition ${
                statusFilter === st ? 'bg-slate-900 text-white' : 'bg-slate-100 text-slate-600 hover:bg-slate-200'
              }`}
            >
              {st.replace(/_/g, ' ')}
            </button>
          ))}
        </div>

        <div className="relative w-full sm:w-64">
          <Search className="w-4 h-4 text-slate-400 absolute left-3 top-2.5" />
          <input
            type="text"
            placeholder="Search visitor, phone, flat..."
            value={search}
            onChange={(e) => setSearch(e.target.value)}
            className="w-full bg-slate-50 border border-slate-200 rounded-xl pl-9 pr-3 py-1.5 text-xs focus:outline-none focus:border-emerald-500"
          />
        </div>
      </div>

      <div className="bg-white rounded-2xl border border-slate-200 shadow-sm overflow-hidden">
        <div className="overflow-x-auto">
          <table className="w-full text-left text-xs">
            <thead className="bg-slate-50 border-b border-slate-200 text-slate-600 font-semibold uppercase tracking-wider text-[11px]">
              <tr>
                <th className="px-5 py-3.5">Visitor</th>
                <th className="px-5 py-3.5">Host Flat</th>
                <th className="px-5 py-3.5">Type & Purpose</th>
                <th className="px-5 py-3.5">Check-In</th>
                <th className="px-5 py-3.5">Check-Out</th>
                <th className="px-5 py-3.5">Status</th>
              </tr>
            </thead>
            <tbody className="divide-y divide-slate-100">
              {loading ? (
                <tr><td colSpan={6} className="text-center py-10 text-slate-400">Loading visitor logs...</td></tr>
              ) : filtered.length === 0 ? (
                <tr><td colSpan={6} className="text-center py-10 text-slate-400">No visitor entries found.</td></tr>
              ) : (
                filtered.map((v) => (
                  <tr key={v.id} className="hover:bg-slate-50/70 transition">
                    <td className="px-5 py-3.5">
                      <p className="font-bold text-slate-900">{v.visitorName}</p>
                      <p className="text-[11px] font-mono text-slate-400">{v.phoneNumber}</p>
                    </td>
                    <td className="px-5 py-3.5 font-bold text-slate-900">
                      Flat {v.flatNumber}
                      <p className="font-normal text-[11px] text-slate-400">{v.buildingName}</p>
                    </td>
                    <td className="px-5 py-3.5">
                      <span className="px-2 py-0.5 rounded bg-slate-100 text-slate-700 font-semibold text-[10px]">
                        {v.purpose}
                      </span>
                      <p className="text-[10px] text-slate-400 mt-0.5">{v.entryType}</p>
                    </td>
                    <td className="px-5 py-3.5 font-mono text-[11px] text-slate-600">
                      {v.checkInTime ? new Date(v.checkInTime).toLocaleString() : '—'}
                    </td>
                    <td className="px-5 py-3.5 font-mono text-[11px] text-slate-600">
                      {v.checkOutTime ? new Date(v.checkOutTime).toLocaleString() : '—'}
                    </td>
                    <td className="px-5 py-3.5">
                      <span className={`px-2 py-0.5 rounded-full text-[10px] font-bold uppercase ${
                        v.status === 'CHECKED_IN'
                          ? 'bg-emerald-100 text-emerald-800'
                          : v.status === 'PENDING_APPROVAL'
                          ? 'bg-amber-100 text-amber-800'
                          : v.status === 'REJECTED'
                          ? 'bg-rose-100 text-rose-800'
                          : 'bg-slate-100 text-slate-700'
                      }`}>
                        {v.status}
                      </span>
                    </td>
                  </tr>
                ))
              )}
            </tbody>
          </table>
        </div>
      </div>
    </div>
  );
};
