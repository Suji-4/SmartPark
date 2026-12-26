
import {
  Wallet,
  CarFront,
  QrCode,
  CheckCircle2,
} from "lucide-react";

import WelcomeBanner from "../components/WelcomeBanner";
import StatCard from "../components/StatCard";
import QuickActions from "../components/QuickActions";
import RecentActivity from "../components/RecentActivity";

function Dashboard({ onNavigate }) {
  const stats = [
    {
      title: "Total Payments",
      value: "₹12,450",
      change: "+12.8%",
      detail: "Compared to last month",
      icon: Wallet,
      color: "bg-blue-50 text-blue-600",
    },
    {
      title: "Active Sessions",
      value: "08",
      change: "+2",
      detail: "Currently parked vehicles",
      icon: CarFront,
      color: "bg-violet-50 text-violet-600",
    },
    {
      title: "QR Passes Generated",
      value: "24",
      change: "+18.2%",
      detail: "This month",
      icon: QrCode,
      color: "bg-emerald-50 text-emerald-600",
    },
    {
      title: "Completed Sessions",
      value: "156",
      change: "+8.4%",
      detail: "Successfully completed",
      icon: CheckCircle2,
      color: "bg-amber-50 text-amber-600",
    },
  ];

  const activities = [
    {
      vehicle: "TN 09 AB 1234",
      type: "Car",
      action: "Parking Entry",
      time: "10:42 AM",
      amount: "₹120",
      status: "Active",
    },
    {
      vehicle: "TN 10 CD 5678",
      type: "Car",
      action: "Payment Completed",
      time: "10:15 AM",
      amount: "₹80",
      status: "Paid",
    },
    {
      vehicle: "TN 11 EF 9012",
      type: "Bike",
      action: "Parking Exit",
      time: "09:50 AM",
      amount: "₹40",
      status: "Completed",
    },
    {
      vehicle: "TN 22 GH 3456",
      type: "Car",
      action: "QR Pass Generated",
      time: "09:25 AM",
      amount: "₹100",
      status: "Confirmed",
    },
  ];

  return (
    <div className="space-y-9">
      <WelcomeBanner
        onMakePayment={() => onNavigate("Payments")}
      />

      <section>
        <div className="mb-5">
          <h2 className="text-lg font-bold text-slate-800">
            Overview
          </h2>
          <p className="mt-1 text-sm text-slate-400">
            Your parking activity at a glance
          </p>
        </div>

        <div className="grid grid-cols-1 gap-5 sm:grid-cols-2 xl:grid-cols-4">
          {stats.map((stat) => (
            <StatCard key={stat.title} {...stat} />
          ))}
        </div>
      </section>

      <QuickActions onNavigate={onNavigate} />

      <RecentActivity activities={activities} />
    </div>
  );
}

export default Dashboard;
