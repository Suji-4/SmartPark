
import { useState } from "react";
import {
  CarFront,
  MapPin,
  Clock3,
  LogOut,
  CheckCircle2,
  AlertCircle,
  LoaderCircle,
  ShieldCheck,
  Receipt,
  ArrowRight,
} from "lucide-react";

import SectionHeading from "../components/SectionHeading";
import { sessionAPI } from "../services/api";

export default function Exit({ bookingId, session, onExitComplete }) {
  const [loading, setLoading] = useState(false);
  const [status, setStatus] = useState("idle");
  const [message, setMessage] = useState("");
  const [exitData, setExitData] = useState(null);

  const handleExit = async () => {
    if (!bookingId) {
      setStatus("error");
      setMessage("Booking ID is missing. Please check your booking.");
      return;
    }

    try {
      setLoading(true);
      setStatus("idle");
      setMessage("");

      const response = await sessionAPI.exit(Number(bookingId));

      setExitData(response.data);
      setStatus("success");
      setMessage("Vehicle exit recorded successfully. Your parking session is complete.");

      onExitComplete(response.data);
    } catch (error) {
      setStatus("error");
      setMessage(
        error.response?.data?.message ||
          "Unable to complete vehicle exit. Please try again."
      );
    } finally {
      setLoading(false);
    }
  };

  const formatDate = (value) => {
    if (!value) return "—";

    return new Date(value).toLocaleString();
  };

  const completedSession = exitData || session;

  return (
    <div className="space-y-8">
      <SectionHeading
        title="Parking Exit"
        subtitle="Complete your parking session and record your vehicle exit."
      />

      <div className="grid gap-6 lg:grid-cols-2">
        {/* Exit Action Card */}
        <div className="overflow-hidden rounded-3xl border border-[#D6E8ED] bg-white shadow-sm">
          <div className="bg-gradient-to-r from-[#075B66] to-[#176B9A] px-6 py-7 text-white">
            <div className="flex items-center gap-3">
              <div className="rounded-xl bg-white/15 p-3">
                <LogOut size={25} />
              </div>
              <div>
                <h3 className="text-lg font-bold">Vehicle Exit</h3>
                <p className="mt-1 text-sm text-white/75">
                  Parking session completion
                </p>
              </div>
            </div>
          </div>

          <div className="p-6 sm:p-8">
            <div className="rounded-2xl border border-[#D6E8ED] bg-[#F0F8FA] p-6 text-center">
              <div className="mx-auto mb-4 flex h-20 w-20 items-center justify-center rounded-2xl bg-white shadow-sm">
                <CarFront size={42} className="text-[#087E8B]" />
              </div>

              <h3 className="text-lg font-bold text-[#123B4A]">
                Ready to Exit?
              </h3>

              <p className="mx-auto mt-2 max-w-xs text-sm leading-6 text-[#526D78]">
                Confirm your vehicle exit to finish the parking session.
              </p>
            </div>

            <button
              type="button"
              onClick={handleExit}
              disabled={loading || status === "success"}
              className="mt-6 flex w-full items-center justify-center gap-2 rounded-xl bg-gradient-to-r from-[#075B66] to-[#176B9A] px-5 py-4 text-sm font-bold text-white shadow-md transition hover:opacity-90 disabled:cursor-not-allowed disabled:opacity-60"
            >
              {loading ? (
                <>
                  <LoaderCircle size={19} className="animate-spin" />
                  Processing Exit...
                </>
              ) : status === "success" ? (
                <>
                  <CheckCircle2 size={19} />
                  Exit Completed
                </>
              ) : (
                <>
                  <LogOut size={19} />
                  Confirm Vehicle Exit
                  <ArrowRight size={18} />
                </>
              )}
            </button>
          </div>
        </div>

        {/* Session Details */}
        <div className="space-y-5">
          <div className="rounded-3xl border border-[#D6E8ED] bg-white p-6 shadow-sm sm:p-7">
            <div className="mb-5 flex items-center gap-3">
              <div className="rounded-xl bg-[#DCEFF7] p-3 text-[#176B9A]">
                <Receipt size={23} />
              </div>

              <div>
                <h3 className="font-bold text-[#123B4A]">
                  Parking Session
                </h3>
                <p className="text-sm text-[#526D78]">
                  Your session information
                </p>
              </div>
            </div>

            <div className="space-y-4">
              <div className="flex items-center justify-between gap-3 border-b border-[#D6E8ED] pb-4">
                <span className="text-sm text-[#526D78]">Booking ID</span>
                <span className="text-sm font-bold text-[#123B4A]">
                  {bookingId || "—"}
                </span>
              </div>

              <div className="flex items-center justify-between gap-3 border-b border-[#D6E8ED] pb-4">
                <span className="text-sm text-[#526D78]">Entry Time</span>
                <span className="text-right text-sm font-semibold text-[#123B4A]">
                  {formatDate(session?.entryTime)}
                </span>
              </div>

              <div className="flex items-center justify-between gap-3 border-b border-[#D6E8ED] pb-4">
                <span className="text-sm text-[#526D78]">Exit Time</span>
                <span className="text-right text-sm font-semibold text-[#123B4A]">
                  {formatDate(completedSession?.exitTime)}
                </span>
              </div>

              <div className="flex items-center justify-between gap-3">
                <span className="text-sm text-[#526D78]">Session Status</span>
                <span className={`rounded-full px-3 py-1 text-xs font-bold ${
                  status === "success"
                    ? "bg-[#D8F0E8] text-[#08765D]"
                    : "bg-[#DCEFF7] text-[#176B9A]"
                }`}>
                  {status === "success" ? "COMPLETED" : "IN PROGRESS"}
                </span>
              </div>
            </div>
          </div>

          <div className="rounded-2xl border border-[#D6E8ED] bg-[#DDF3F0] p-5">
            <div className="flex items-start gap-3">
              <ShieldCheck
                size={23}
                className="mt-0.5 shrink-0 text-[#087E8B]"
              />
              <div>
                <h4 className="font-bold text-[#123B4A]">
                  Secure Exit Process
                </h4>
                <p className="mt-1 text-sm leading-6 text-[#526D78]">
                  Your exit time will be recorded when you confirm your vehicle
                  exit. You can then view your parking receipt.
                </p>
              </div>
            </div>
          </div>

          <div className="rounded-2xl border border-[#D6E8ED] bg-white p-5">
            <div className="flex items-center gap-3">
              <MapPin size={20} className="text-[#087E8B]" />
              <div>
                <p className="text-sm font-semibold text-[#123B4A]">
                  Parking Exit Gate
                </p>
                <p className="text-xs text-[#526D78]">
                  Complete your exit at the designated gate.
                </p>
              </div>
            </div>

            <div className="mt-4 flex items-center gap-3">
              <Clock3 size={20} className="text-[#087E8B]" />
              <p className="text-sm text-[#526D78]">
                Your parking duration is recorded by the system.
              </p>
            </div>
          </div>
        </div>
      </div>

      {/* Result Message */}
      {status !== "idle" && (
        <div
          className={`flex items-start gap-3 rounded-2xl border p-5 ${
            status === "success"
              ? "border-[#B9E4D3] bg-[#D8F0E8]"
              : "border-red-200 bg-red-50"
          }`}
        >
          {status === "success" ? (
            <CheckCircle2 size={22} className="mt-0.5 shrink-0 text-[#08765D]" />
          ) : (
            <AlertCircle size={22} className="mt-0.5 shrink-0 text-red-600" />
          )}

          <div>
            <p
              className={`font-bold ${
                status === "success" ? "text-[#08765D]" : "text-red-700"
              }`}
            >
              {status === "success" ? "Exit Successful" : "Exit Failed"}
            </p>

            <p
              className={`mt-1 text-sm ${
                status === "success" ? "text-[#08765D]" : "text-red-600"
              }`}
            >
              {message}
            </p>
          </div>
        </div>
      )}
    </div>
  );
}
