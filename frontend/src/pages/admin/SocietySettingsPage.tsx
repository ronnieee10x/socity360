import React, { useEffect, useState } from 'react';
import api from '../../services/api';
import { useToast } from '../../context/ToastContext';
import { Settings, Building2, Save } from 'lucide-react';

export const SocietySettingsPage: React.FC = () => {
  const { showToast } = useToast();
  const [loading, setLoading] = useState(true);
  const [savingProfile, setSavingProfile] = useState(false);
  const [savingSettings, setSavingSettings] = useState(false);

  const [profile, setProfile] = useState({
    code: '',
    registrationNumber: '',
    name: '',
    addressLine: '',
    city: '',
    state: '',
    pinCode: '',
  });

  const [settings, setSettings] = useState({
    billingCycle: 'MONTHLY',
    defaultMaintenanceAmount: 3500,
    lateFeePercentage: 5.0,
    visitorCurfew: '23:00',
    requireWalkInApproval: true,
  });

  useEffect(() => {
    const loadCurrent = async () => {
      try {
        setLoading(true);
        const res = await api.get('/societies/current');
        const soc = res.data?.data;
        if (soc) {
          setProfile({
            code: soc.code || '',
            registrationNumber: soc.registrationNumber || '',
            name: soc.name || '',
            addressLine: soc.addressLine || '',
            city: soc.city || '',
            state: soc.state || '',
            pinCode: soc.pinCode || '',
          });
          if (soc.settings) {
            try {
              const parsed = JSON.parse(soc.settings);
              setSettings((prev) => ({ ...prev, ...parsed }));
            } catch {
              // Keep defaults if settings string wasn't JSON
            }
          }
        }
      } catch {
        showToast('error', 'Failed to load society workspace settings');
      } finally {
        setLoading(false);
      }
    };
    loadCurrent();
  }, []);

  const handleSaveProfile = async (e: React.FormEvent) => {
    e.preventDefault();
    try {
      setSavingProfile(true);
      await api.put('/societies/current', {
        name: profile.name,
        addressLine: profile.addressLine,
        city: profile.city,
        state: profile.state,
        pinCode: profile.pinCode,
      });
      showToast('success', 'Society profile updated successfully.');
    } catch (err: any) {
      showToast('error', err.response?.data?.message || 'Failed to update profile');
    } finally {
      setSavingProfile(false);
    }
  };

  const handleSaveSettings = async (e: React.FormEvent) => {
    e.preventDefault();
    try {
      setSavingSettings(true);
      await api.put('/societies/current/settings', settings);
      showToast('success', 'Operational policies saved successfully.');
    } catch (err: any) {
      showToast('error', err.response?.data?.message || 'Failed to update settings');
    } finally {
      setSavingSettings(false);
    }
  };

  if (loading) {
    return (
      <div className="flex justify-center py-20">
        <div className="w-8 h-8 border-4 border-emerald-500 border-t-transparent rounded-full animate-spin" />
      </div>
    );
  }

  return (
    <div className="space-y-6">
      <div>
        <h2 className="text-xl font-bold text-slate-900 flex items-center gap-2">
          <Settings className="w-5 h-5 text-emerald-600" />
          Society Profile & Operational Policies
        </h2>
        <p className="text-xs text-slate-500 mt-1">Manage tenant workspace information, billing defaults, and security rules</p>
      </div>

      <div className="grid grid-cols-1 lg:grid-cols-2 gap-6">
        {/* Society Profile */}
        <form onSubmit={handleSaveProfile} className="bg-white rounded-2xl border border-slate-200 p-6 shadow-sm space-y-4 text-xs">
          <div className="flex items-center justify-between border-b border-slate-100 pb-3">
            <h3 className="font-bold text-slate-900 text-sm flex items-center gap-2">
              <Building2 className="w-4 h-4 text-emerald-600" />
              Workspace Profile
            </h3>
            <span className="font-mono text-[11px] px-2 py-0.5 bg-slate-100 rounded border border-slate-200 text-slate-600">
              {profile.code}
            </span>
          </div>

          <div>
            <label className="block font-semibold text-slate-700 mb-1">Society Name</label>
            <input
              type="text"
              required
              value={profile.name}
              onChange={(e) => setProfile({ ...profile, name: e.target.value })}
              className="w-full border border-slate-200 rounded-lg p-2.5 focus:outline-none focus:border-emerald-500"
            />
          </div>

          <div>
            <label className="block font-semibold text-slate-700 mb-1">Registration Number (Immutable)</label>
            <input
              type="text"
              disabled
              value={profile.registrationNumber}
              className="w-full bg-slate-50 border border-slate-200 rounded-lg p-2.5 text-slate-500 font-mono"
            />
          </div>

          <div>
            <label className="block font-semibold text-slate-700 mb-1">Address</label>
            <textarea
              rows={2}
              required
              value={profile.addressLine}
              onChange={(e) => setProfile({ ...profile, addressLine: e.target.value })}
              className="w-full border border-slate-200 rounded-lg p-2.5 focus:outline-none focus:border-emerald-500"
            />
          </div>

          <div className="grid grid-cols-3 gap-3">
            <div>
              <label className="block font-semibold text-slate-700 mb-1">City</label>
              <input
                type="text"
                required
                value={profile.city}
                onChange={(e) => setProfile({ ...profile, city: e.target.value })}
                className="w-full border border-slate-200 rounded-lg p-2.5 focus:outline-none focus:border-emerald-500"
              />
            </div>
            <div>
              <label className="block font-semibold text-slate-700 mb-1">State</label>
              <input
                type="text"
                required
                value={profile.state}
                onChange={(e) => setProfile({ ...profile, state: e.target.value })}
                className="w-full border border-slate-200 rounded-lg p-2.5 focus:outline-none focus:border-emerald-500"
              />
            </div>
            <div>
              <label className="block font-semibold text-slate-700 mb-1">PIN Code</label>
              <input
                type="text"
                required
                value={profile.pinCode}
                onChange={(e) => setProfile({ ...profile, pinCode: e.target.value })}
                className="w-full border border-slate-200 rounded-lg p-2.5 focus:outline-none focus:border-emerald-500"
              />
            </div>
          </div>

          <div className="pt-2 flex justify-end">
            <button
              type="submit"
              disabled={savingProfile}
              className="inline-flex items-center gap-1.5 px-4 py-2 bg-slate-900 hover:bg-slate-800 text-white font-bold rounded-xl transition disabled:opacity-50"
            >
              <Save className="w-3.5 h-3.5 text-emerald-400" />
              <span>{savingProfile ? 'Saving...' : 'Save Profile'}</span>
            </button>
          </div>
        </form>

        {/* Operational Policies */}
        <form onSubmit={handleSaveSettings} className="bg-white rounded-2xl border border-slate-200 p-6 shadow-sm space-y-4 text-xs">
          <div className="border-b border-slate-100 pb-3">
            <h3 className="font-bold text-slate-900 text-sm">Billing & Gate Policies</h3>
          </div>

          <div className="grid grid-cols-2 gap-3">
            <div>
              <label className="block font-semibold text-slate-700 mb-1">Billing Cycle</label>
              <select
                value={settings.billingCycle}
                onChange={(e) => setSettings({ ...settings, billingCycle: e.target.value })}
                className="w-full border border-slate-200 rounded-lg p-2.5 focus:outline-none focus:border-emerald-500"
              >
                <option value="MONTHLY">Monthly</option>
                <option value="QUARTERLY">Quarterly</option>
                <option value="ANNUAL">Annual</option>
              </select>
            </div>
            <div>
              <label className="block font-semibold text-slate-700 mb-1">Default Maintenance Fee (₹)</label>
              <input
                type="number"
                min={0}
                value={settings.defaultMaintenanceAmount}
                onChange={(e) => setSettings({ ...settings, defaultMaintenanceAmount: Number(e.target.value) })}
                className="w-full border border-slate-200 rounded-lg p-2.5 focus:outline-none focus:border-emerald-500"
              />
            </div>
          </div>

          <div className="grid grid-cols-2 gap-3">
            <div>
              <label className="block font-semibold text-slate-700 mb-1">Late Fee Penalty (%)</label>
              <input
                type="number"
                step="0.5"
                min={0}
                value={settings.lateFeePercentage}
                onChange={(e) => setSettings({ ...settings, lateFeePercentage: Number(e.target.value) })}
                className="w-full border border-slate-200 rounded-lg p-2.5 focus:outline-none focus:border-emerald-500"
              />
            </div>
            <div>
              <label className="block font-semibold text-slate-700 mb-1">Visitor Gate Curfew</label>
              <input
                type="time"
                value={settings.visitorCurfew}
                onChange={(e) => setSettings({ ...settings, visitorCurfew: e.target.value })}
                className="w-full border border-slate-200 rounded-lg p-2.5 focus:outline-none focus:border-emerald-500"
              />
            </div>
          </div>

          <label className="flex items-center gap-2.5 p-3 rounded-xl bg-slate-50 border border-slate-200 cursor-pointer">
            <input
              type="checkbox"
              checked={settings.requireWalkInApproval}
              onChange={(e) => setSettings({ ...settings, requireWalkInApproval: e.target.checked })}
              className="rounded text-emerald-600"
            />
            <div>
              <div className="font-semibold text-slate-800">Require Host Resident Approval for Walk-Ins</div>
              <div className="text-[11px] text-slate-500">Default gate security policy for unannounced visitors</div>
            </div>
          </label>

          <div className="pt-2 flex justify-end">
            <button
              type="submit"
              disabled={savingSettings}
              className="inline-flex items-center gap-1.5 px-4 py-2 bg-emerald-500 hover:bg-emerald-600 text-white font-bold rounded-xl transition disabled:opacity-50"
            >
              <Save className="w-3.5 h-3.5" />
              <span>{savingSettings ? 'Saving...' : 'Update Policies'}</span>
            </button>
          </div>
        </form>
      </div>
    </div>
  );
};
