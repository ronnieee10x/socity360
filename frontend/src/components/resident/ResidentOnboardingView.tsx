import React, { useEffect, useState } from 'react';
import { useAuth } from '../../context/AuthContext';
import { useToast } from '../../context/ToastContext';
import api from '../../services/api';
import { Flat, OccupancyResponseDto } from '../../types';
import { getDefaultDashboardForRole } from '../../routes/ProtectedRoute';
import { useNavigate } from 'react-router-dom';
import {
  Building2,
  Home,
  FileCheck2,
  Clock,
  CheckCircle2,
  XCircle,
  RefreshCw,
  Send
} from 'lucide-react';

interface SocietyOption {
  id: string;
  name: string;
  code: string;
  city: string;
}

interface ResidentOnboardingViewProps {
  onVerified?: () => void;
}

export const ResidentOnboardingView: React.FC<ResidentOnboardingViewProps> = ({ onVerified }) => {
  const { user, refreshSession } = useAuth();
  const { showToast } = useToast();
  const navigate = useNavigate();

  const [occupancy, setOccupancy] = useState<OccupancyResponseDto | null>(null);
  const [societies, setSocieties] = useState<SocietyOption[]>([]);
  const [selectedSocietyId, setSelectedSocietyId] = useState<string>(user?.societyId || '');
  const [flats, setFlats] = useState<Flat[]>([]);
  const [selectedFlatId, setSelectedFlatId] = useState('');
  const [occupancyType, setOccupancyType] = useState<'OWNER' | 'TENANT'>('OWNER');
  const [documentProofUrl, setDocumentProofUrl] = useState('');
  const [loading, setLoading] = useState(true);
  const [submitting, setSubmitting] = useState(false);
  const [checkingStatus, setCheckingStatus] = useState(false);

  const loadInitialState = async () => {
    try {
      setLoading(true);
      const [occRes, socRes] = await Promise.all([
        api.get('/residents/my-occupancy').catch(() => ({ data: { data: null } })),
        api.get('/societies/public-list').catch(() => ({ data: { data: [] } })),
      ]);

      setOccupancy(occRes.data?.data || null);
      const socList = socRes.data?.data || [];
      setSocieties(socList);

      const targetSociety = user?.societyId || socList[0]?.id || '';
      if (targetSociety) {
        setSelectedSocietyId(targetSociety);
        await loadFlats(targetSociety);
      }
    } finally {
      setLoading(false);
    }
  };

  const loadFlats = async (socId: string) => {
    if (!socId) {
      setFlats([]);
      return;
    }
    try {
      const res = await api.get(`/residents/onboarding-flats?societyId=${socId}`);
      setFlats(res.data?.data || []);
    } catch {
      setFlats([]);
    }
  };

  useEffect(() => {
    loadInitialState();
  }, []);

  const handleSubmitJoinRequest = async (e: React.FormEvent) => {
    e.preventDefault();
    if (!selectedFlatId) {
      showToast('error', 'Please select your apartment/flat unit.');
      return;
    }

    try {
      setSubmitting(true);
      const res = await api.post('/residents/join-request', {
        flatId: selectedFlatId,
        occupancyType,
        documentProofUrl: documentProofUrl.trim() || undefined,
      });
      if (res.data?.success) {
        setOccupancy(res.data.data);
        showToast('success', 'Flat KYC request submitted! Awaiting Society Admin approval.');
      }
    } catch (err: any) {
      showToast('error', err.response?.data?.message || 'Unable to submit KYC request.');
    } finally {
      setSubmitting(false);
    }
  };

  const handleRefreshApproval = async () => {
    try {
      setCheckingStatus(true);
      const freshUser = await refreshSession();
      if (freshUser && freshUser.status === 'ACTIVE') {
        showToast('success', 'KYC approved! Redirecting to your verified resident dashboard...');
        if (onVerified) onVerified();
        navigate(getDefaultDashboardForRole(freshUser.role));
      } else {
        await loadInitialState();
        showToast('info', 'Your KYC verification is still pending admin review.');
      }
    } finally {
      setCheckingStatus(false);
    }
  };

  if (loading) {
    return (
      <div className="flex justify-center py-16">
        <div className="w-8 h-8 border-4 border-emerald-500 border-t-transparent rounded-full animate-spin" />
      </div>
    );
  }

  // Case 1: Pending KYC application exists
  if (occupancy && (occupancy.status === 'PENDING' || occupancy.status === 'UNDER_REVIEW')) {
    return (
      <div className="max-w-2xl mx-auto bg-white rounded-2xl border border-amber-200 p-8 shadow-sm space-y-6">
        <div className="flex items-start gap-4">
          <div className="w-12 h-12 rounded-2xl bg-amber-50 border border-amber-200 flex items-center justify-center text-amber-600 shrink-0">
            <Clock className="w-6 h-6" />
          </div>
          <div>
            <span className="text-[11px] font-bold uppercase tracking-wider px-2.5 py-0.5 rounded-full bg-amber-100 text-amber-800">
              {occupancy.status} Verification
            </span>
            <h2 className="text-xl font-bold text-slate-900 mt-2">Resident KYC Awaiting Approval</h2>
            <p className="text-xs text-slate-600 mt-1 leading-relaxed">
              Your join request has been submitted to your Society Administrator and Management Committee. Protected community features (payments, passes, bookings) unlock automatically upon approval.
            </p>
          </div>
        </div>

        <div className="bg-slate-50 rounded-xl border border-slate-200 p-4 text-xs space-y-2">
          <div className="flex justify-between">
            <span className="text-slate-500">Requested Flat:</span>
            <span className="font-bold text-slate-900">
              Flat {occupancy.flatNumber} ({occupancy.buildingName} — {occupancy.wingName})
            </span>
          </div>
          <div className="flex justify-between">
            <span className="text-slate-500">Residency Role:</span>
            <span className="font-bold text-emerald-700">{occupancy.occupancyType}</span>
          </div>
          <div className="flex justify-between">
            <span className="text-slate-500">Submitted On:</span>
            <span className="text-slate-700">{new Date(occupancy.createdAt).toLocaleString()}</span>
          </div>
        </div>

        <div className="flex justify-end">
          <button
            type="button"
            onClick={handleRefreshApproval}
            disabled={checkingStatus}
            className="inline-flex items-center gap-2 px-4 py-2.5 bg-slate-900 hover:bg-slate-800 text-white font-bold text-xs rounded-xl transition disabled:opacity-50"
          >
            <RefreshCw className={`w-3.5 h-3.5 ${checkingStatus ? 'animate-spin' : ''}`} />
            <span>{checkingStatus ? 'Checking Status...' : 'Refresh Verification Status'}</span>
          </button>
        </div>
      </div>
    );
  }

  // Case 2: Approved in DB, session just needs refresh
  if (occupancy && occupancy.status === 'APPROVED') {
    return (
      <div className="max-w-xl mx-auto bg-white rounded-2xl border border-emerald-200 p-8 shadow-sm text-center space-y-4">
        <CheckCircle2 className="w-12 h-12 text-emerald-500 mx-auto" />
        <h2 className="text-xl font-bold text-slate-900">Your Flat KYC Is Approved!</h2>
        <p className="text-xs text-slate-500">
          Your residency for Flat {occupancy.flatNumber} has been verified. Click below to activate your workspace session.
        </p>
        <button
          type="button"
          onClick={handleRefreshApproval}
          disabled={checkingStatus}
          className="px-6 py-2.5 bg-emerald-500 hover:bg-emerald-600 text-white font-bold text-xs rounded-xl transition"
        >
          {checkingStatus ? 'Activating Workspace...' : 'Enter Verified Dashboard'}
        </button>
      </div>
    );
  }

  // Case 3: No request submitted yet, or previous request REJECTED (allow re-submission)
  return (
    <div className="max-w-2xl mx-auto space-y-6">
      {occupancy && occupancy.status === 'REJECTED' && (
        <div className="bg-rose-50 border border-rose-200 rounded-2xl p-5 flex items-start gap-3">
          <XCircle className="w-5 h-5 text-rose-600 shrink-0 mt-0.5" />
          <div className="text-xs text-rose-900">
            <p className="font-bold">Previous KYC Request Rejected</p>
            <p className="mt-1">Reason: {occupancy.rejectionReason || 'Documents could not be verified.'}</p>
            <p className="mt-1 text-rose-700">Please review your details and submit an updated request below.</p>
          </div>
        </div>
      )}

      <div className="bg-white rounded-2xl border border-slate-200 p-6 sm:p-8 shadow-sm">
        <div className="flex items-center gap-3 pb-4 border-b border-slate-100 mb-6">
          <div className="w-10 h-10 rounded-xl bg-emerald-50 border border-emerald-200 flex items-center justify-center text-emerald-600">
            <FileCheck2 className="w-5 h-5" />
          </div>
          <div>
            <h2 className="text-lg font-bold text-slate-900">Complete Resident KYC & Flat Selection</h2>
            <p className="text-xs text-slate-500">Link your account to your flat to unlock resident services</p>
          </div>
        </div>

        <form onSubmit={handleSubmitJoinRequest} className="space-y-4 text-xs">
          <div>
            <label className="block font-semibold text-slate-700 mb-1">Housing Society *</label>
            <div className="relative">
              <Building2 className="w-4 h-4 text-slate-400 absolute left-3 top-2.5" />
              <select
                required
                value={selectedSocietyId}
                onChange={(e) => {
                  setSelectedSocietyId(e.target.value);
                  setSelectedFlatId('');
                  loadFlats(e.target.value);
                }}
                className="w-full border border-slate-200 rounded-xl pl-9 pr-3 py-2.5 focus:outline-none focus:border-emerald-500"
              >
                <option value="">Select Active Housing Society</option>
                {societies.map((s) => (
                  <option key={s.id} value={s.id}>
                    {s.name} ({s.city})
                  </option>
                ))}
              </select>
            </div>
          </div>

          <div>
            <label className="block font-semibold text-slate-700 mb-1">Building, Wing & Flat Unit *</label>
            <div className="relative">
              <Home className="w-4 h-4 text-slate-400 absolute left-3 top-2.5" />
              <select
                required
                value={selectedFlatId}
                onChange={(e) => setSelectedFlatId(e.target.value)}
                className="w-full border border-slate-200 rounded-xl pl-9 pr-3 py-2.5 focus:outline-none focus:border-emerald-500"
              >
                <option value="">
                  {flats.length === 0 ? 'No flats configured in selected society yet' : 'Select Your Flat'}
                </option>
                {flats.map((f) => (
                  <option key={f.id} value={f.id}>
                    Flat {f.flatNumber} — {f.buildingName} ({f.wingName}) • {f.flatType}
                  </option>
                ))}
              </select>
            </div>
          </div>

          <div>
            <label className="block font-semibold text-slate-700 mb-1.5">Occupancy Type *</label>
            <div className="grid grid-cols-2 gap-3">
              <button
                type="button"
                onClick={() => setOccupancyType('OWNER')}
                className={`p-3 rounded-xl border text-left transition ${
                  occupancyType === 'OWNER'
                    ? 'border-emerald-500 bg-emerald-50 text-emerald-900 ring-1 ring-emerald-500'
                    : 'border-slate-200 hover:bg-slate-50 text-slate-700'
                }`}
              >
                <div className="font-bold">Flat Owner</div>
                <div className="text-[11px] opacity-75 mt-0.5">Property deed holder / landlord</div>
              </button>
              <button
                type="button"
                onClick={() => setOccupancyType('TENANT')}
                className={`p-3 rounded-xl border text-left transition ${
                  occupancyType === 'TENANT'
                    ? 'border-emerald-500 bg-emerald-50 text-emerald-900 ring-1 ring-emerald-500'
                    : 'border-slate-200 hover:bg-slate-50 text-slate-700'
                }`}
              >
                <div className="font-bold">Resident Tenant</div>
                <div className="text-[11px] opacity-75 mt-0.5">Lease / rent agreement holder</div>
              </button>
            </div>
          </div>

          <div>
            <label className="block font-semibold text-slate-700 mb-1">
              Supporting Document URL / Reference (Deed or Lease Agreement)
            </label>
            <input
              type="url"
              placeholder="https://docs.example.com/sale-deed-or-lease.pdf"
              value={documentProofUrl}
              onChange={(e) => setDocumentProofUrl(e.target.value)}
              className="w-full border border-slate-200 rounded-xl px-3 py-2.5 focus:outline-none focus:border-emerald-500"
            />
          </div>

          <div className="pt-2 flex justify-end">
            <button
              type="submit"
              disabled={submitting || !selectedFlatId}
              className="inline-flex items-center gap-2 px-6 py-2.5 bg-emerald-500 hover:bg-emerald-600 text-white font-bold rounded-xl transition shadow-sm disabled:opacity-50"
            >
              <Send className="w-3.5 h-3.5" />
              <span>{submitting ? 'Submitting KYC Request...' : 'Submit Verification Request'}</span>
            </button>
          </div>
        </form>
      </div>
    </div>
  );
};
