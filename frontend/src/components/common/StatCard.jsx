import clsx from 'clsx'
import { TrendingUp, TrendingDown } from 'lucide-react'

export default function StatCard({ title, value, sub, trend, icon: Icon, color = 'blue' }) {
  const colorMap = {
    blue:  'bg-primary-50 text-primary-600',
    green: 'bg-success-50 text-success-600',
    red:   'bg-danger-50 text-danger-600',
    amber: 'bg-amber-50 text-amber-600',
    purple:'bg-purple-50 text-purple-600',
  }

  const isPos = trend >= 0

  return (
    <div className="card flex items-start justify-between">
      <div>
        <p className="text-sm text-gray-500 font-medium">{title}</p>
        <p className="text-2xl font-bold text-gray-900 mt-1">{value}</p>
        {sub != null && (
          <div className={clsx('flex items-center gap-1 mt-1 text-sm font-medium',
            isPos ? 'text-success-600' : 'text-danger-500')}>
            {isPos ? <TrendingUp size={14} /> : <TrendingDown size={14} />}
            <span>{sub}</span>
          </div>
        )}
      </div>
      {Icon && (
        <div className={clsx('w-10 h-10 rounded-lg flex items-center justify-center', colorMap[color])}>
          <Icon size={20} />
        </div>
      )}
    </div>
  )
}
