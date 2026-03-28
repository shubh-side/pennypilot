import { useState } from 'react';
import { useAuth } from '../hooks/useAuth';

export default function SettingsPage() {
  const { user } = useAuth();
  const [displayName, setDisplayName] = useState(user?.displayName || '');
  const [currency, setCurrency] = useState(user?.currency || 'USD');
  const [timezone, setTimezone] = useState(user?.timezone || 'UTC');
  const [saved, setSaved] = useState(false);

  const handleSubmit = (e: React.FormEvent) => {
    e.preventDefault();
    // TODO: call api.patch('/auth/me', { displayName, currency, timezone })
    setSaved(true);
    setTimeout(() => setSaved(false), 3000);
  };

  return (
    <div className="mx-auto max-w-2xl space-y-6">
      <div>
        <h2 className="font-heading text-2xl text-surface-50">Settings</h2>
        <p className="mt-1 text-sm text-surface-400">Manage your account preferences</p>
      </div>

      <form onSubmit={handleSubmit} className="card space-y-5">
        <h3 className="text-lg font-semibold text-surface-100">Profile</h3>

        {saved && (
          <div className="rounded-lg bg-green-500/10 px-4 py-3 text-sm text-green-400" role="status">
            Settings saved successfully!
          </div>
        )}

        <div>
          <label htmlFor="settings-email" className="label">Email</label>
          <input
            id="settings-email"
            type="email"
            value={user?.email || ''}
            disabled
            className="input-field opacity-50"
          />
          <p className="mt-1 text-xs text-surface-500">Email cannot be changed</p>
        </div>

        <div>
          <label htmlFor="settings-name" className="label">Display Name</label>
          <input
            id="settings-name"
            type="text"
            value={displayName}
            onChange={(e) => setDisplayName(e.target.value)}
            className="input-field"
          />
        </div>

        <div className="grid gap-4 sm:grid-cols-2">
          <div>
            <label htmlFor="settings-currency" className="label">Currency</label>
            <select
              id="settings-currency"
              value={currency}
              onChange={(e) => setCurrency(e.target.value)}
              className="input-field"
            >
              <option value="USD">USD ($)</option>
              <option value="EUR">EUR (&#8364;)</option>
              <option value="GBP">GBP (&pound;)</option>
              <option value="JPY">JPY (&yen;)</option>
              <option value="INR">INR (&#8377;)</option>
              <option value="CAD">CAD (C$)</option>
              <option value="AUD">AUD (A$)</option>
            </select>
          </div>

          <div>
            <label htmlFor="settings-tz" className="label">Timezone</label>
            <select
              id="settings-tz"
              value={timezone}
              onChange={(e) => setTimezone(e.target.value)}
              className="input-field"
            >
              <option value="UTC">UTC</option>
              <option value="America/New_York">Eastern (US)</option>
              <option value="America/Chicago">Central (US)</option>
              <option value="America/Denver">Mountain (US)</option>
              <option value="America/Los_Angeles">Pacific (US)</option>
              <option value="Europe/London">London</option>
              <option value="Europe/Berlin">Berlin</option>
              <option value="Asia/Tokyo">Tokyo</option>
              <option value="Asia/Kolkata">India</option>
            </select>
          </div>
        </div>

        <button type="submit" className="btn-primary">Save Changes</button>
      </form>

      <div className="card space-y-4">
        <h3 className="text-lg font-semibold text-surface-100">Notification Preferences</h3>
        <div className="space-y-3">
          {[
            { id: 'budget-alerts', label: 'Budget threshold alerts', desc: 'Get notified when you approach or exceed a budget limit' },
            { id: 'weekly-summary', label: 'Weekly spending summary', desc: 'Receive a summary of your weekly spending every Monday' },
            { id: 'daily-digest', label: 'Daily transaction digest', desc: 'Get a daily recap of your transactions' },
          ].map(({ id, label, desc }) => (
            <label key={id} htmlFor={id} className="flex items-start gap-3 cursor-pointer">
              <input
                id={id}
                type="checkbox"
                defaultChecked={id === 'budget-alerts'}
                className="mt-0.5 h-4 w-4 rounded border-surface-600 bg-surface-800 text-primary-600 focus:ring-primary-500"
              />
              <div>
                <p className="text-sm font-medium text-surface-200">{label}</p>
                <p className="text-xs text-surface-500">{desc}</p>
              </div>
            </label>
          ))}
        </div>
      </div>
    </div>
  );
}
